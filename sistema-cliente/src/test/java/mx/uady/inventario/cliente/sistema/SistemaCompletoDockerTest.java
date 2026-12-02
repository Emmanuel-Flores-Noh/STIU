package mx.uady.inventario.cliente.sistema;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.command.InspectContainerResponse;
import com.github.dockerjava.api.model.HostConfig;
import com.google.gson.JsonObject;
import mx.uady.inventario.cliente.controller.EjecutorAsincrono;
import mx.uady.inventario.cliente.controller.RegistroVentaController;
import mx.uady.inventario.cliente.controller.VistaController;
import mx.uady.inventario.cliente.error.ComunicacionException;
import mx.uady.inventario.cliente.error.DescripcionError;
import mx.uady.inventario.cliente.error.TraductorErrores;
import mx.uady.inventario.cliente.model.Catalogos;
import mx.uady.inventario.cliente.model.MercanciaDTO;
import mx.uady.inventario.cliente.model.PrecioHistorialDTO;
import mx.uady.inventario.cliente.model.QrDTO;
import mx.uady.inventario.cliente.model.TiendaDTO;
import mx.uady.inventario.cliente.model.UsuarioDTO;
import mx.uady.inventario.cliente.network.ClienteTCP;
import mx.uady.inventario.cliente.network.ConfiguracionNetwork;
import mx.uady.inventario.cliente.network.VentaService;
import mx.uady.inventario.common.contrato.EstadoRespuesta;
import mx.uady.inventario.common.contrato.Respuesta;
import mx.uady.inventario.common.contrato.Solicitud;
import mx.uady.inventario.common.error.CodigoError;
import mx.uady.inventario.common.servicio.Operaciones;
import mx.uady.inventario.common.servicio.Servicios;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.ComposeContainer;
import org.testcontainers.containers.ContainerState;
import org.testcontainers.containers.wait.strategy.Wait;

import javax.swing.SwingUtilities;
import java.io.File;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Pruebas de caja negra de punta a punta de los requisitos que abarcan todo el sistema
 * (RNF-02, RNF-09, RNF-13, RNF-22, RNF-35 y RNF-37; casos CP-100, CP-101, CP-103, CP-109,
 * CP-110, CP-111, CP-117 y CP-119 del plan de pruebas del sistema completo).
 *
 * <p>Levanta MariaDB, el Broker y el Sistema 1 reales con
 * {@code src/test/resources/docker/sistema-compose.yml} y los usa desde el código del Sistema 2
 * (controlador, servicio y cliente TCP), configurado solo con la dirección del Broker.
 * Los casos comparten la pila y se ejecutan en orden porque cada uno parte de los datos que deja
 * el anterior (las unidades vendidas no vuelven al almacén).</p>
 *
 * <p>Requiere Docker en ejecución: {@code mvn -Pdocker test}. La primera ejecución construye las
 * imágenes y puede tardar varios minutos.</p>
 */
@Tag("docker")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SistemaCompletoDockerTest {

    private static final String BROKER = "broker";
    private static final String SISTEMA1 = "sistema-centralizado";
    private static final String MARIADB = "mariadb";
    private static final int PUERTO_BROKER = 5100;
    private static final int PUERTO_SISTEMA1 = 6100;
    private static final int PUERTO_SISTEMA1_MOVIDO = 6200;
    private static final int TIMEOUT_CLIENTE_MS = 22_000;

    private static ComposeContainer pila;
    private static DockerClient docker;
    private static ConfiguracionNetwork configuracion;
    /** El Sistema 2 "abierto": se crea una vez y no se reinicia en toda la clase (RNF-22). */
    private static VentaService sistema2;
    private static RegistroVentaController controlador;
    private static final BlockingQueue<String> avisosVista = new LinkedBlockingQueue<>();
    private static String contenedorMovido;

    @BeforeAll
    static void levantarPila() {
        pila = new ComposeContainer(new File("src/test/resources/docker/sistema-compose.yml"))
                .withBuild(true)
                // Contraseñas desechables por ejecución: no hay credenciales escritas en el código (RNF-27).
                .withEnv("DB_ROOT_PASSWORD", UUID.randomUUID().toString())
                .withEnv("DB_PASSWORD", UUID.randomUUID().toString())
                .withRemoveVolumes(true)
                .withRemoveImages(ComposeContainer.RemoveImages.LOCAL)
                .withExposedService(BROKER, PUERTO_BROKER,
                        Wait.forListeningPort().withStartupTimeout(Duration.ofMinutes(10)))
                .waitingFor(SISTEMA1, Wait.forLogMessage(".*Proveedor registrado en el broker.*\\n", 1)
                        .withStartupTimeout(Duration.ofMinutes(10)));
        pila.start();
        docker = DockerClientFactory.instance().client();

        // El Sistema 2 se configura igual que en producción: solo con las variables del Broker.
        configuracion = ConfiguracionNetwork.desdeMapa(Map.of(
                ConfiguracionNetwork.VAR_BROKER_HOST, pila.getServiceHost(BROKER, PUERTO_BROKER),
                ConfiguracionNetwork.VAR_BROKER_PUERTO, String.valueOf(pila.getServicePort(BROKER, PUERTO_BROKER)),
                ConfiguracionNetwork.VAR_CLIENT_TIMEOUT, String.valueOf(TIMEOUT_CLIENTE_MS)));
        sistema2 = nuevoSistema2();
        controlador = new RegistroVentaController(vistaQueAnota(), sistema2, EjecutorAsincrono.swing());
    }

    @AfterAll
    static void bajarPila() {
        if (contenedorMovido != null) {
            docker.removeContainerCmd(contenedorMovido).withForce(true).exec();
        }
        if (pila != null) {
            pila.stop();
        }
    }

    // ------------------------------------------------------------------ RNF-35

    @Test
    @Order(1)
    @Tag("RNF-35")
    @DisplayName("RNF-35 · Los contenedores arrancan en orden: MariaDB, el Broker y por último el Sistema 1")
    void ordenDeArranque() {
        Instant mariadb = inicio(MARIADB);
        Instant broker = inicio(BROKER);
        Instant sistema1 = inicio(SISTEMA1);
        assertTrue(mariadb.isBefore(broker), "MariaDB (" + mariadb + ") debe arrancar antes que el Broker (" + broker + ")");
        assertTrue(broker.isBefore(sistema1), "El Broker (" + broker + ") debe arrancar antes que el Sistema 1 (" + sistema1 + ")");

        // El Sistema 1 encontró al Broker escuchando al primer intento: no tuvo que esperarlo.
        String logSistema1 = contenedor(SISTEMA1).getLogs();
        assertTrue(logSistema1.contains("Proveedor registrado en el broker broker:5100 como sistema-centralizado:6100"), logSistema1);
        assertFalse(logSistema1.toLowerCase().contains("reintent"), "El registro no debió reintentarse:\n" + logSistema1);
    }

    // ------------------------------------------------------------------ RNF-09 y RNF-13

    @Test
    @Order(2)
    @Tag("RNF-09")
    @Tag("RNF-13")
    @DisplayName("RNF-09, RNF-13 · Con solo la dirección del Broker, el Sistema 2 consulta al Sistema 1 en puertos configurados por variables")
    void elSistema2SoloConoceAlBroker() throws Exception {
        // El Sistema 1 no publica ningún puerto en el host: el Sistema 2 no podría llamarlo directo.
        InspectContainerResponse s1 = docker.inspectContainerCmd(contenedor(SISTEMA1).getContainerId()).exec();
        assertTrue(s1.getHostConfig().getPortBindings() == null
                        || s1.getHostConfig().getPortBindings().getBindings().isEmpty(),
                "El Sistema 1 no debe publicar puertos en el host");

        Catalogos catalogos = sistema2.cargarCatalogos();
        assertEquals(3, catalogos.tiendas().size(), "Tiendas del seed");
        assertEquals(2, catalogos.usuarios().size(), "Usuarios con rol Proveedor del seed");
        assertEquals(List.of("SN-UADY-0001", "SN-UADY-0003", "SN-UADY-0005", "SN-UADY-0006", "SN-UADY-0007", "SN-UADY-0009"),
                catalogos.mercancia().stream().map(MercanciaDTO::getNumeroSerie).sorted().toList());

        // Puertos distintos de los por defecto (5000/6000), puestos solo con variables de entorno.
        String bitacora = contenedor(BROKER).getLogs();
        assertTrue(bitacora.contains("Broker iniciado en el puerto 5100 con pool de 16 hilos"), bitacora);
        assertTrue(bitacora.contains("[REGISTRO]") && bitacora.contains("registrar inventario -> sistema-centralizado:6100"), bitacora);
        for (String operacion : List.of("gestorTiendas.listarTiendas", "gestorTiendas.listarUsuarios", "inventario.listarInventario")) {
            assertTrue(bitacora.lines().anyMatch(l -> l.contains(operacion + " -> sistema-centralizado:6100 | EXITO")),
                    "El Broker debió enrutar " + operacion + " al Sistema 1:\n" + bitacora);
        }
    }

    // ------------------------------------------------------------------ RNF-02

    @Test
    @Order(3)
    @Tag("RNF-02")
    @DisplayName("RNF-02 · 20 clientes simultáneos consultan a través del Broker y cada uno recibe su propia respuesta")
    void veinteClientesSimultaneosConsultan() throws Exception {
        int clientes = 20;
        CyclicBarrier salida = new CyclicBarrier(clientes);
        ExecutorService hilos = Executors.newFixedThreadPool(clientes);
        try {
            List<Future<String>> resultados = new ArrayList<>();
            for (int i = 0; i < clientes; i++) {
                int n = i;
                resultados.add(hilos.submit(() -> {
                    VentaService cliente = nuevoSistema2();
                    salida.await(30, TimeUnit.SECONDS);
                    if (n % 2 == 0) {
                        String serie = String.format("SN-UADY-%04d", n / 2 + 1);
                        QrDTO qr = cliente.obtenerQr(serie);
                        assertEquals(serie, qr.getNumeroSerie(), "El cliente " + n + " recibió el QR de otra unidad");
                        assertFalse(qr.getPngBase64() == null || qr.getPngBase64().isBlank());
                        return serie;
                    }
                    int producto = n / 2 % 5 + 1;
                    PrecioHistorialDTO historial = cliente.obtenerHistorialPrecios(producto);
                    assertEquals(Integer.valueOf(producto), historial.getIdProducto(), "El cliente " + n + " recibió el historial de otro producto");
                    return "producto " + producto;
                }));
            }
            List<String> obtenidos = new ArrayList<>();
            for (Future<String> resultado : resultados) {
                obtenidos.add(resultado.get(2, TimeUnit.MINUTES));
            }
            assertEquals(clientes, obtenidos.size());
        } finally {
            hilos.shutdownNow();
        }

        long exitos = contenedor(BROKER).getLogs().lines()
                .filter(l -> (l.contains("inventario.obtenerQr") || l.contains("gestorPrecios.listarPreciosProducto"))
                        && l.contains("| EXITO |"))
                .count();
        assertEquals(clientes, exitos, "La bitácora del Broker debe registrar 20 solicitudes exitosas");
    }

    @Test
    @Order(4)
    @Tag("RNF-02")
    @Tag("RF-18")
    @DisplayName("RNF-02 · 20 clientes simultáneos venden 5 unidades: cada unidad se vende una vez y nadie recibe un error de comunicación")
    void veinteClientesSimultaneosVenden() throws Exception {
        List<String> unidades = List.of("SN-UADY-0001", "SN-UADY-0003", "SN-UADY-0005", "SN-UADY-0006", "SN-UADY-0007");
        int clientes = 20;
        CyclicBarrier salida = new CyclicBarrier(clientes);
        ExecutorService hilos = Executors.newFixedThreadPool(clientes);
        List<Future<String>> resultados = new ArrayList<>();
        try {
            for (int i = 0; i < clientes; i++) {
                String serie = unidades.get(i % unidades.size());
                resultados.add(hilos.submit(() -> {
                    VentaService cliente = nuevoSistema2();
                    salida.await(30, TimeUnit.SECONDS);
                    try {
                        assertNotNull(cliente.registrarVenta(serie, 2L, 4L), "La venta debe devolver su fecha");
                        return "VENDIDA " + serie;
                    } catch (ComunicacionException e) {
                        return "RECHAZADA " + serie + " " + e.getCodigoError() + " " + e.getMessage();
                    }
                }));
            }
            List<String> obtenidos = new ArrayList<>();
            for (Future<String> resultado : resultados) {
                obtenidos.add(resultado.get(2, TimeUnit.MINUTES));
            }
            List<String> vendidas = obtenidos.stream().filter(r -> r.startsWith("VENDIDA")).sorted().toList();
            List<String> rechazadas = obtenidos.stream().filter(r -> r.startsWith("RECHAZADA")).toList();
            assertEquals(unidades.stream().map(s -> "VENDIDA " + s).toList(), vendidas, "Cada unidad se vende exactamente una vez");
            assertEquals(15, rechazadas.size());
            for (String rechazo : rechazadas) {
                assertTrue(rechazo.contains(CodigoError.PARAMETROS_INVALIDOS.name()) && rechazo.contains("La mercancía ya fue vendida"),
                        "Los demás deben recibir el rechazo de negocio, no un error de comunicación: " + rechazo);
            }
        } finally {
            hilos.shutdownNow();
        }
        assertEquals(List.of("SN-UADY-0009"),
                sistema2.listarInventarioDisponible().stream().map(MercanciaDTO::getNumeroSerie).toList());
    }

    // ------------------------------------------------------------------ RNF-37

    @Test
    @Order(5)
    @Tag("RNF-37")
    @DisplayName("RNF-37 · Los errores que ve el encargado y la bitácora del Broker están en español")
    void erroresYBitacoraEnEspanol() throws Exception {
        List<String> mensajes = new ArrayList<>();
        // Venta de una unidad vendida, producto inexistente, servicio desconocido.
        mensajes.add(mensajeDe(() -> sistema2.registrarVenta("SN-UADY-0002", 2L, 4L)));
        mensajes.add(mensajeDe(() -> sistema2.obtenerHistorialPrecios(999)));
        mensajes.add(mensajeDe(() -> nuevoCliente().invocar("servicioInexistente", Operaciones.LISTAR_TIENDAS, null)));

        // Proveedor registrado en un puerto donde nadie escucha: la JDK lanza "Connection refused".
        ClienteTCP cliente = nuevoCliente();
        JsonObject registro = new JsonObject();
        registro.addProperty("servicio", "pruebaRnf37");
        registro.addProperty("host", SISTEMA1);
        registro.addProperty("puerto", 6999);
        Respuesta alta = cliente.enviarSolicitud(Solicitud.crear("rnf37-alta", Servicios.BROKER, Operaciones.REGISTRAR_PROVEEDOR, registro));
        assertEquals(EstadoRespuesta.EXITO, alta.getEstado(), String.valueOf(alta.getMensajeError()));
        String rechazada = mensajeDe(() -> nuevoCliente().invocar("pruebaRnf37", Operaciones.LISTAR_TIENDAS, null));
        assertTrue(rechazada.contains("el proveedor rechazo la conexion"), rechazada);
        mensajes.add(rechazada);
        JsonObject baja = new JsonObject();
        baja.addProperty("servicio", "pruebaRnf37");
        cliente.enviarSolicitud(Solicitud.crear("rnf37-baja", Servicios.BROKER, Operaciones.REMOVER_PROVEEDOR, baja));

        for (String mensaje : mensajes) {
            assertTrue(SistemaCompletoArquitecturaTest.estaEnEspanol(mensaje), "Mensaje al encargado en inglés: «" + mensaje + "»");
        }

        List<String> lineas = contenedor(BROKER).getLogs().lines()
                .filter(l -> l.startsWith("[BROKER]") || l.startsWith("[REGISTRO]") || l.startsWith("Broker iniciado"))
                .toList();
        assertTrue(lineas.size() > 50, "Se esperaba la bitácora de todas las pruebas anteriores");
        List<String> enIngles = lineas.stream()
                // El identificador y los nombres de servicios/operaciones son datos, no texto de la bitácora.
                .map(l -> l.replaceAll("id=\\S+", "").replaceAll("\\b\\w+\\.\\w+\\b", ""))
                .filter(l -> !SistemaCompletoArquitecturaTest.estaEnEspanol(l))
                .toList();
        assertTrue(enIngles.isEmpty(), "Líneas de la bitácora con texto en inglés:\n" + String.join("\n", enIngles));
        assertTrue(lineas.stream().anyMatch(l -> l.contains("pruebaRnf37") && l.contains("rechazo la conexion")),
                "La bitácora debe anotar el rechazo en español:\n" + String.join("\n", lineas));
    }

    // ------------------------------------------------------------------ RNF-22

    @Test
    @Order(6)
    @Tag("RNF-22")
    @DisplayName("RNF-22 · Con el Sistema 1 detenido, el Sistema 2 abierto muestra un aviso en español y permite reintentar")
    void conElSistema1DetenidoElSistema2AvisaYSigueAbierto() throws Exception {
        docker.stopContainerCmd(contenedor(SISTEMA1).getContainerId()).withTimeout(10).exec();
        avisosVista.clear();

        SwingUtilities.invokeAndWait(controlador::cargarListas);
        String aviso = esperarAviso("reintentar|", 60);
        assertTrue(aviso.contains("No se pudieron cargar las listas."), aviso);
        assertTrue(SistemaCompletoArquitecturaTest.estaEnEspanol(aviso), aviso);
    }

    @Test
    @Order(7)
    @Tag("RNF-22")
    @DisplayName("RNF-22 · El Sistema 1 se mueve a otro host y puerto, se registra de nuevo y el Sistema 2 vende sin reiniciarse")
    void elSistema1CambiaDeHostYPuertoSinReiniciarElSistema2() throws Exception {
        InspectContainerResponse original = docker.inspectContainerCmd(contenedor(SISTEMA1).getContainerId()).exec();
        String red = original.getNetworkSettings().getNetworks().keySet().iterator().next();
        String nombre = "stiu-sistema1-movido-" + UUID.randomUUID().toString().substring(0, 8);
        // Misma imagen y variables; solo cambian SERVICE_HOST y SERVICE_PORT (RNF-13).
        List<String> entorno = Arrays.stream(original.getConfig().getEnv())
                .filter(v -> !v.startsWith("SERVICE_PORT=") && !v.startsWith("SERVICE_HOST="))
                .collect(Collectors.toCollection(ArrayList::new));
        entorno.add("SERVICE_PORT=" + PUERTO_SISTEMA1_MOVIDO);
        entorno.add("SERVICE_HOST=" + nombre);
        CreateContainerResponse creado = docker.createContainerCmd(original.getImageId())
                .withName(nombre)
                .withEnv(entorno)
                .withHostConfig(HostConfig.newHostConfig().withNetworkMode(red))
                .exec();
        contenedorMovido = creado.getId();
        docker.startContainerCmd(contenedorMovido).exec();

        // El Sistema 1 movido se registra solo al arrancar (RF-16); el Broker sustituye la ubicación.
        String destino = nombre + ":" + PUERTO_SISTEMA1_MOVIDO;
        esperarHasta(() -> contenedor(BROKER).getLogs().contains("registrar " + Servicios.GESTOR_TIENDAS + " -> " + destino), 120,
                "El Broker no recibió el nuevo registro del Sistema 1");

        // El mismo Sistema 2, sin reiniciarse ni reconfigurarse, registra una venta.
        avisosVista.clear();
        SwingUtilities.invokeAndWait(() -> controlador.registrarVenta(
                new MercanciaDTO("SN-UADY-0009", 5, "Tablet Samsung Galaxy Tab", "EN_ALMACEN"),
                new TiendaDTO(2L, "Tienda Facultad de Ingenieria", "Periferico Norte"),
                new UsuarioDTO(2L, "Carlos", "Mendez")));
        String aviso = esperarAviso("exito|", 60);
        assertTrue(aviso.contains("SN-UADY-0009"), aviso);

        assertTrue(contenedor(BROKER).getLogs().lines().anyMatch(l ->
                        l.contains("gestorTiendas.actualizarTiendaVenta -> " + destino + " | EXITO")),
                "La venta debió enrutarse al Sistema 1 en su nueva ubicación");
        assertTrue(sistema2.listarInventarioDisponible().isEmpty(), "SN-UADY-0009 ya no debe estar disponible");
    }

    // ------------------------------------------------------------------ utilidades

    private static VentaService nuevoSistema2() {
        return new VentaService(nuevoCliente());
    }

    private static ClienteTCP nuevoCliente() {
        return new ClienteTCP(configuracion.brokerHost(), configuracion.brokerPuerto(), configuracion.timeoutMs());
    }

    private static ContainerState contenedor(String servicio) {
        return pila.getContainerByServiceName(servicio).orElseThrow();
    }

    private static Instant inicio(String servicio) {
        return Instant.parse(docker.inspectContainerCmd(contenedor(servicio).getContainerId()).exec().getState().getStartedAt());
    }

    /** Mensaje que vería el encargado si la llamada falla. */
    private static String mensajeDe(LlamadaRemota llamada) {
        try {
            llamada.ejecutar();
        } catch (Exception e) {
            DescripcionError descripcion = TraductorErrores.describir(e);
            return descripcion.titulo() + ": " + descripcion.mensaje();
        }
        return fail("La llamada debía fallar");
    }

    private static String esperarAviso(String prefijo, int segundos) throws InterruptedException {
        long limite = System.nanoTime() + TimeUnit.SECONDS.toNanos(segundos);
        List<String> vistos = new ArrayList<>();
        while (System.nanoTime() < limite) {
            String aviso = avisosVista.poll(1, TimeUnit.SECONDS);
            if (aviso != null) {
                vistos.add(aviso);
                if (aviso.startsWith(prefijo)) {
                    return aviso;
                }
            }
        }
        return fail("La vista no mostró el aviso «" + prefijo + "»; avisos: " + vistos);
    }

    private static void esperarHasta(Condicion condicion, int segundos, String mensaje) throws InterruptedException {
        long limite = System.nanoTime() + TimeUnit.SECONDS.toNanos(segundos);
        while (System.nanoTime() < limite) {
            if (condicion.cumple()) {
                return;
            }
            Thread.sleep(500);
        }
        fail(mensaje);
    }

    /** Vista del Sistema 2 que anota los avisos al encargado en lugar de mostrarlos. */
    private static VistaController vistaQueAnota() {
        return (VistaController) Proxy.newProxyInstance(VistaController.class.getClassLoader(),
                new Class<?>[]{VistaController.class}, (proxy, metodo, args) -> {
                    switch (metodo.getName()) {
                        case "mostrarMensajeExito" -> avisosVista.add("exito|" + args[0]);
                        case "mostrarMensajeError" -> avisosVista.add("error|" + args[0]);
                        case "mostrarDialogoReintentar" -> avisosVista.add("reintentar|" + args[0] + "|" + args[1]);
                        case "hashCode" -> {
                            return System.identityHashCode(proxy);
                        }
                        case "equals" -> {
                            return proxy == args[0];
                        }
                        case "toString" -> {
                            return "VistaQueAnota";
                        }
                        default -> {
                        }
                    }
                    return null;
                });
    }

    @FunctionalInterface
    private interface LlamadaRemota {
        void ejecutar() throws Exception;
    }

    @FunctionalInterface
    private interface Condicion {
        boolean cumple();
    }
}
