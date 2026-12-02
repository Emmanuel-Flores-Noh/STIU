package mx.uady.inventario.cliente.sistema;

import mx.uady.inventario.cliente.error.ComunicacionError;
import mx.uady.inventario.cliente.error.ComunicacionException;
import mx.uady.inventario.cliente.error.DescripcionError;
import mx.uady.inventario.cliente.error.TraductorErrores;
import mx.uady.inventario.cliente.util.PantallaTipo;
import mx.uady.inventario.common.error.CodigoError;
import mx.uady.inventario.common.servicio.Operaciones;
import mx.uady.inventario.common.servicio.Servicios;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de caja negra de los requisitos que abarcan todo el sistema y se verifican
 * revisando los cuatro módulos a la vez: RNF-09, RNF-11, RNF-12, RNF-13, RNF-35 y RNF-37
 * (casos CP-102, CP-104 a CP-106, CP-108, CP-116 y CP-118 del plan de pruebas del sistema completo).
 *
 * <p>Viven en el módulo del Sistema 2 porque es el que integra el sistema desde el punto de
 * vista del usuario, pero solo leen archivos del repositorio: no agregan dependencias entre
 * módulos. Se ejecutan con {@code mvn test} desde la raíz o desde {@code sistema-cliente}.</p>
 */
class SistemaCompletoArquitecturaTest {

    private static final List<String> MODULOS = List.of("common", "broker", "sistema-centralizado", "sistema-cliente");

    /** Palabras en inglés que delatan un mensaje sin traducir (RNF-37). */
    private static final Pattern INGLES = Pattern.compile(
            "\\b(the|and|failed|refused|connection|could|unable|exception|not|found|unknown|server|"
                    + "request|response|timed|out|reset|invalid|error occurred|null)\\b",
            Pattern.CASE_INSENSITIVE);

    private static Path raiz;

    @BeforeAll
    static void ubicarRaiz() {
        Path actual = Path.of("").toAbsolutePath();
        raiz = Files.exists(actual.resolve("docker-compose.yml")) ? actual : actual.getParent();
        assertTrue(Files.exists(raiz.resolve("docker-compose.yml")), "No se encontró la raíz del repositorio desde " + actual);
    }

    // ------------------------------------------------------------------ RNF-09

    @Test
    @Tag("RNF-09")
    @DisplayName("RNF-09 · El cliente y el proveedor no se conocen: solo se comunican a través del Broker")
    void clienteYProveedorNoSeConocen() {
        // Ninguno de los tres componentes declara una dependencia hacia otro; solo hacia common.
        assertDependeSoloDeCommon("sistema-cliente");
        assertDependeSoloDeCommon("sistema-centralizado");
        assertDependeSoloDeCommon("broker");

        Map<Path, String> cliente = codigo("sistema-cliente");
        Map<Path, String> proveedor = codigo("sistema-centralizado");

        // El Sistema 2 no importa clases del Sistema 1 ni conoce su host, su puerto o sus variables.
        assertNingunoContiene(cliente, Pattern.compile("mx\\.uady\\.inventario\\.(central|broker)\\b"), "clases del Sistema 1 o del Broker");
        assertNingunoContiene(cliente, Pattern.compile("SERVICE_PORT|SERVICE_HOST|\"sistema-centralizado\"|\\b6000\\b"), "datos de conexión del Sistema 1");
        // El Sistema 1 no importa clases del Sistema 2 ni del Broker.
        assertNingunoContiene(proveedor, Pattern.compile("mx\\.uady\\.inventario\\.(cliente|broker)\\b"), "clases del Sistema 2 o del Broker");

        // El único socket que abre cada sistema va hacia el Broker.
        assertEquals(Set.of("ConexionTCP.java"), archivosQueContienen(cliente, "new Socket("),
                "En el Sistema 2 solo ConexionTCP abre sockets (hacia BROKER_HOST:BROKER_PORT)");
        assertEquals(Set.of("RegistradorBroker.java"), archivosQueContienen(proveedor, "new Socket("),
                "En el Sistema 1 solo RegistradorBroker abre sockets de salida (hacia el Broker)");
    }

    // ------------------------------------------------------------------ RNF-11

    @Test
    @Tag("RNF-11")
    @DisplayName("RNF-11 · Los tres componentes usan el contrato de mensajes del módulo common")
    void losTresComponentesUsanElContratoDeCommon() {
        List<String> clases = List.of(
                "common.contrato.Solicitud", "common.contrato.Respuesta", "common.error.CodigoError",
                "common.servicio.Servicios", "common.servicio.Operaciones", "common.json.GsonFactory");
        for (String modulo : List.of("broker", "sistema-centralizado", "sistema-cliente")) {
            String codigo = String.join("\n", codigo(modulo).values());
            for (String clase : clases) {
                assertTrue(codigo.contains("import mx.uady.inventario." + clase + ";"),
                        modulo + " debe usar mx.uady.inventario." + clase);
            }
        }
    }

    @Test
    @Tag("RNF-11")
    @DisplayName("RNF-11 · Nadie fuera de common redefine el contrato, crea su propio Gson o escribe a mano los nombres de servicios")
    void nadieDuplicaElContrato() throws IllegalAccessException {
        Set<String> nombres = new LinkedHashSet<>();
        nombres.addAll(valoresDeConstantes(Servicios.class));
        nombres.addAll(valoresDeConstantes(Operaciones.class));
        assertTrue(nombres.size() >= 12, "Se esperaban los nombres de servicios y operaciones del contrato: " + nombres);
        // "broker" también es la etiqueta de destino de la bitácora (RF-55) y el host del Broker en Docker;
        // no se usa como nombre de servicio fuera de common.
        nombres.remove(Servicios.BROKER);

        for (String modulo : List.of("broker", "sistema-centralizado", "sistema-cliente")) {
            Map<Path, String> codigo = codigo(modulo);
            assertNingunoContiene(codigo, Pattern.compile(
                            "\\b(class|record|enum|interface)\\s+(Solicitud|Respuesta|EstadoRespuesta|CodigoError|Servicios|Operaciones|GsonFactory)\\b"),
                    "una copia de una clase del contrato");
            assertNingunoContiene(codigo, Pattern.compile("new\\s+Gson(Builder)?\\s*\\("), "un Gson propio en lugar de GsonFactory");
            for (String nombre : nombres) {
                assertNingunoContiene(codigo, Pattern.compile("\"" + Pattern.quote(nombre) + "\""),
                        "el literal \"" + nombre + "\" en lugar de la constante de common");
            }
        }
    }

    // ------------------------------------------------------------------ RNF-12

    @Test
    @Tag("RNF-12")
    @DisplayName("RNF-12 · Sistema 1 y Sistema 2 separan modelo, controlador, vista y servicios; la vista no toca la red ni la base de datos")
    void capasMvcSeparadas() {
        assertPaquetes("sistema-centralizado", "mx/uady/inventario/central",
                "model", "controller", "view", "service", "repository", "network");
        assertPaquetes("sistema-cliente", "mx/uady/inventario/cliente",
                "model", "controller", "view", "network");

        Pattern prohibidoEnVista = Pattern.compile(
                "import\\s+mx\\.uady\\.inventario\\.\\w+\\.(network|repository|service\\.jdbc)\\."
                        + "|import\\s+mx\\.uady\\.inventario\\.common\\.(contrato|json)\\."
                        + "|new\\s+(Server)?Socket\\s*\\(|DriverManager|PreparedStatement|ResultSet\\b|java\\.sql\\.Connection");
        assertNingunoContiene(soloPaquete(codigo("sistema-centralizado"), "/view/"), prohibidoEnVista,
                "acceso a red, repositorios, JDBC o al contrato JSON desde la vista del Sistema 1");
        assertNingunoContiene(soloPaquete(codigo("sistema-cliente"), "/view/"), prohibidoEnVista,
                "acceso a red o al contrato JSON desde la vista del Sistema 2");

        // SwingWorker se usa en un solo punto por sistema, y los controladores lanzan su trabajo con él.
        assertEquals(Set.of("TareaAsync.java"), archivosQueContienen(codigo("sistema-centralizado"), "SwingWorker"));
        assertEquals(Set.of("EjecutorAsincrono.java"), archivosQueContienen(codigo("sistema-cliente"), "SwingWorker"));
        assertTrue(archivosQueContienen(soloPaquete(codigo("sistema-centralizado"), "/controller/"), "TareaAsync")
                        .containsAll(Set.of("ProductoController.java", "MercanciaController.java", "VentaController.java", "VentaHistorialController.java")),
                "Los controladores del Sistema 1 deben ejecutar su trabajo con TareaAsync");
        assertTrue(archivosQueContienen(soloPaquete(codigo("sistema-cliente"), "/controller/"), "ejecutor.ejecutar(")
                        .containsAll(Set.of("RegistroVentaController.java", "ProductoController.java")),
                "Los controladores del Sistema 2 deben llamar a la red con EjecutorAsincrono");
    }

    // ------------------------------------------------------------------ RNF-13

    @Test
    @Tag("RNF-13")
    @DisplayName("RNF-13 · Puertos, hosts, tiempos límite, reintentos y pools se leen solo de variables de entorno")
    void configuracionSoloConVariablesDeEntorno() throws IOException {
        Map<Path, String> todo = new LinkedHashMap<>();
        for (String modulo : List.of("broker", "sistema-centralizado", "sistema-cliente")) {
            todo.putAll(codigo(modulo));
        }

        // System.getenv solo se lee en las clases de configuración y en el punto de entrada del Sistema 1 (QR_DIR).
        assertEquals(Set.of("ConfiguracionBroker.java", "ConfiguracionServicio.java", "ConfiguracionBD.java",
                        "ConfiguracionNetwork.java", "Main.java"),
                archivosQueContienen(todo, "System.getenv"));
        assertNingunoContiene(todo, Pattern.compile("System\\.getProperty|Properties\\(\\)|\\.properties\""),
                "otra fuente de configuración (propiedades del sistema o archivos .properties)");

        // Ningún socket se abre con un host o un puerto escritos en el código.
        assertNingunoContiene(todo, Pattern.compile("(InetSocketAddress|Socket|ServerSocket)\\s*\\([^)]*(\"[^\"]*\"|\\b\\d{2,5}\\b)"),
                "un host o un puerto literal al abrir un socket");
        Map<Path, String> sinConfiguracion = new LinkedHashMap<>(todo);
        sinConfiguracion.keySet().removeIf(p -> p.getFileName().toString().startsWith("Configuracion"));
        assertNingunoContiene(sinConfiguracion, Pattern.compile("\"(localhost|127\\.0\\.0\\.1|mariadb|sistema-centralizado)\""),
                "un host escrito fuera de las clases de configuración");

        // Cada variable que leen los sistemas está documentada en .env.example y la pasa docker-compose.yml.
        String envEjemplo = Files.readString(raiz.resolve(".env.example"), StandardCharsets.UTF_8);
        String compose = Files.readString(raiz.resolve("docker-compose.yml"), StandardCharsets.UTF_8);
        Set<String> variables = new LinkedHashSet<>();
        Matcher m = Pattern.compile("VAR_\\w+\\s*=\\s*\"([A-Z_]+)\"").matcher(String.join("\n", todo.values()));
        while (m.find()) {
            variables.add(m.group(1));
        }
        variables.add("QR_DIR");
        assertTrue(variables.containsAll(Set.of("BROKER_PORT", "BROKER_POOL_SIZE", "BROKER_TIMEOUT_CONEXION_MS",
                "BROKER_TIMEOUT_LECTURA_MS", "BROKER_REINTENTOS", "SERVICE_PORT", "SERVICE_HOST", "SERVICE_POOL_SIZE",
                "BROKER_HOST", "DB_HOST", "DB_PASSWORD", "CLIENT_TIMEOUT_MS")), "Variables encontradas: " + variables);
        List<String> faltantes = new ArrayList<>();
        for (String variable : variables) {
            if (!Pattern.compile("(?m)^#?\\s*" + variable + "=").matcher(envEjemplo).find()) {
                faltantes.add(variable + " (no está en .env.example)");
            }
            if (!Pattern.compile("(?m)^\\s+" + variable + ":").matcher(compose).find()) {
                faltantes.add(variable + " (docker-compose.yml no la pasa)");
            }
        }
        assertTrue(faltantes.isEmpty(), "Variables sin documentar o sin pasar: " + faltantes);
    }

    // ------------------------------------------------------------------ RNF-35

    @Test
    @Tag("RNF-35")
    @DisplayName("RNF-35 · docker-compose.yml arranca MariaDB, luego el Broker y por último el Sistema 1")
    void ordenDeArranqueEnDockerCompose() throws IOException {
        Map<String, String> servicios = serviciosDeCompose(
                Files.readString(raiz.resolve("docker-compose.yml"), StandardCharsets.UTF_8));

        String mariadb = servicios.get("mariadb");
        String broker = servicios.get("broker");
        String sistema1 = servicios.get("sistema-centralizado");
        assertTrue(mariadb.contains("healthcheck:"), "MariaDB debe tener healthcheck");
        assertTrue(broker.contains("healthcheck:"), "El Broker debe tener healthcheck");
        assertFalse(mariadb.contains("depends_on:"), "MariaDB es el primero: no depende de nadie");

        assertTrue(dependeSano(broker, "mariadb"), "El Broker debe esperar a que MariaDB esté sana:\n" + broker);
        assertFalse(broker.contains("sistema-centralizado:\n"), "El Broker no debe esperar al Sistema 1");
        assertTrue(dependeSano(sistema1, "mariadb"), "El Sistema 1 debe esperar a MariaDB:\n" + sistema1);
        assertTrue(dependeSano(sistema1, "broker"), "El Sistema 1 debe esperar al Broker:\n" + sistema1);
    }

    // ------------------------------------------------------------------ RNF-37

    @Test
    @Tag("RNF-37")
    @DisplayName("RNF-37 · Los mensajes del contrato y los que ve el encargado del Sistema 2 están en español")
    void mensajesEnEspanol() {
        List<String> textos = new ArrayList<>();
        for (CodigoError codigo : CodigoError.values()) {
            textos.add(codigo.getMensajePorDefecto());
            // Sin mensaje del servidor y con el mensaje por defecto, como llegaría del Broker.
            agregar(textos, TraductorErrores.describir(ComunicacionException.servidor(codigo, null)));
            agregar(textos, TraductorErrores.describir(ComunicacionException.servidor(codigo, codigo.getMensajePorDefecto())));
        }
        for (ComunicacionError tipo : ComunicacionError.values()) {
            agregar(textos, TraductorErrores.describir(new ComunicacionException(tipo, "detalle interno", null)));
        }
        agregar(textos, TraductorErrores.describir(new IOException("Connection reset")));
        agregar(textos, TraductorErrores.describir(new IllegalStateException("Unexpected")));
        for (PantallaTipo pantalla : PantallaTipo.values()) {
            textos.add(pantalla.getMensaje());
        }

        for (String texto : textos) {
            assertFalse(texto == null || texto.isBlank(), "Mensaje vacío en " + textos);
            assertFalse(INGLES.matcher(texto).find(), "Mensaje con palabras en inglés: «" + texto + "»");
        }
    }

    /**
     * Comprueba si un texto está en español con la misma regla que usa esta clase.
     *
     * @param texto el texto a revisar
     * @return {@code true} si no contiene palabras en inglés de la lista
     */
    static boolean estaEnEspanol(String texto) {
        return !INGLES.matcher(texto).find();
    }

    // ------------------------------------------------------------------ utilidades

    private static void agregar(List<String> textos, DescripcionError descripcion) {
        textos.add(descripcion.titulo());
        textos.add(descripcion.mensaje());
    }

    /** Código fuente de {@code src/main/java} del módulo, sin comentarios. */
    private static Map<Path, String> codigo(String modulo) {
        Path base = raiz.resolve(modulo).resolve("src/main/java");
        Map<Path, String> archivos = new LinkedHashMap<>();
        try (Stream<Path> rutas = Files.walk(base)) {
            for (Path ruta : rutas.filter(p -> p.toString().endsWith(".java")).toList()) {
                archivos.put(ruta, sinComentarios(Files.readString(ruta, StandardCharsets.UTF_8)));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        assertFalse(archivos.isEmpty(), "Sin código en " + base);
        return archivos;
    }

    private static String sinComentarios(String fuente) {
        String sinBloques = fuente.replaceAll("(?s)/\\*.*?\\*/", "");
        return sinBloques.replaceAll("(?m)//[^\"\\n]*$", "");
    }

    private static Map<Path, String> soloPaquete(Map<Path, String> codigo, String paquete) {
        Map<Path, String> filtrado = new LinkedHashMap<>();
        codigo.forEach((ruta, texto) -> {
            if (ruta.toString().replace('\\', '/').contains(paquete)) {
                filtrado.put(ruta, texto);
            }
        });
        assertFalse(filtrado.isEmpty(), "No hay clases en el paquete " + paquete);
        return filtrado;
    }

    private static Set<String> archivosQueContienen(Map<Path, String> codigo, String texto) {
        Set<String> archivos = new LinkedHashSet<>();
        codigo.forEach((ruta, contenido) -> {
            if (contenido.contains(texto)) {
                archivos.add(ruta.getFileName().toString());
            }
        });
        return archivos;
    }

    private static void assertNingunoContiene(Map<Path, String> codigo, Pattern patron, String descripcion) {
        List<String> hallazgos = new ArrayList<>();
        codigo.forEach((ruta, contenido) -> {
            Matcher m = patron.matcher(contenido);
            if (m.find()) {
                hallazgos.add(raiz.relativize(ruta) + " → " + m.group());
            }
        });
        assertTrue(hallazgos.isEmpty(), "Se encontró " + descripcion + ":\n" + String.join("\n", hallazgos));
    }

    private static void assertDependeSoloDeCommon(String modulo) {
        // Solo cuentan las dependencias del código de producción; las de alcance test (por ejemplo,
        // la prueba de integración del Sistema 1 que levanta un Broker real) no viajan en el jar.
        String pom = leer(raiz.resolve(modulo).resolve("pom.xml"));
        StringBuilder dependencias = new StringBuilder();
        Matcher bloque = Pattern.compile("(?s)<dependency>.*?</dependency>").matcher(
                pom.substring(pom.indexOf("<dependencies>"), pom.lastIndexOf("</dependencies>")));
        while (bloque.find()) {
            if (!bloque.group().contains("<scope>test</scope>")) {
                dependencias.append(bloque.group());
            }
        }
        assertTrue(dependencias.toString().contains("<artifactId>common</artifactId>"), modulo + " debe depender de common");
        for (String otro : MODULOS) {
            if (!otro.equals("common") && !otro.equals(modulo)) {
                assertFalse(dependencias.toString().contains("<artifactId>" + otro + "</artifactId>"),
                        modulo + " no debe depender de " + otro);
            }
        }
    }

    private static void assertPaquetes(String modulo, String raizPaquetes, String... paquetes) {
        Path base = raiz.resolve(modulo).resolve("src/main/java").resolve(raizPaquetes);
        for (String paquete : paquetes) {
            assertTrue(Files.isDirectory(base.resolve(paquete)), modulo + " debe tener el paquete " + paquete);
        }
    }

    private static Set<String> valoresDeConstantes(Class<?> clase) throws IllegalAccessException {
        Set<String> valores = new LinkedHashSet<>();
        for (Field campo : clase.getDeclaredFields()) {
            if (Modifier.isStatic(campo.getModifiers()) && campo.getType() == String.class) {
                valores.add((String) campo.get(null));
            }
        }
        return valores;
    }

    /** Separa docker-compose.yml en el bloque de texto de cada servicio. */
    static Map<String, String> serviciosDeCompose(String compose) {
        String seccion = compose.substring(compose.startsWith("services:") ? 0 : compose.indexOf("\nservices:"));
        int fin = seccion.indexOf("\nnetworks:");
        seccion = fin > 0 ? seccion.substring(0, fin) : seccion;
        Map<String, String> servicios = new LinkedHashMap<>();
        Matcher m = Pattern.compile("(?m)^  ([a-z][\\w-]*):\\s*$").matcher(seccion);
        List<int[]> posiciones = new ArrayList<>();
        List<String> nombres = new ArrayList<>();
        while (m.find()) {
            nombres.add(m.group(1));
            posiciones.add(new int[]{m.start(), m.end()});
        }
        for (int i = 0; i < nombres.size(); i++) {
            int desde = posiciones.get(i)[1];
            int hasta = i + 1 < nombres.size() ? posiciones.get(i + 1)[0] : seccion.length();
            servicios.put(nombres.get(i), seccion.substring(desde, hasta).replaceAll("(?m)^\\s*#.*\\n", ""));
        }
        return servicios;
    }

    private static boolean dependeSano(String bloque, String servicio) {
        int depende = bloque.indexOf("depends_on:");
        return depende >= 0 && Pattern.compile("\\n\\s+" + Pattern.quote(servicio) + ":\\s*\\n\\s+condition:\\s*service_healthy")
                .matcher(bloque.substring(depende)).find();
    }

    private static String leer(Path ruta) {
        try {
            return Files.readString(ruta, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
