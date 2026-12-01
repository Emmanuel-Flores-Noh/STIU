package mx.uady.inventario.broker;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verificación estructural del módulo {@code broker} conforme a RNF-10:
 * organización en paquetes sin lógica de negocio ni acceso a base de datos.
 */
class BrokerArquitecturaTest {

    private static final Path RAIZ_MAIN = Path.of("src/main/java/mx/uady/inventario/broker");

    @Test
    @DisplayName("RNF-10 · El Broker se organiza en network, registry, routing, util y model sin lógica de negocio ni JDBC")
    void organizacionDePaquetesYSinLogicaDeNegocio() throws IOException {
        assertTrue(Files.isDirectory(RAIZ_MAIN), "Debe existir el directorio fuente del broker");

        Set<String> paquetes;
        try (Stream<Path> dirs = Files.list(RAIZ_MAIN)) {
            paquetes = dirs.filter(Files::isDirectory)
                    .map(p -> p.getFileName().toString())
                    .collect(Collectors.toSet());
        }

        assertTrue(paquetes.containsAll(Set.of("network", "registry", "routing", "util")),
                "El broker debe contener los paquetes network, registry, routing y util: " + paquetes);
        assertTrue(Set.of("network", "registry", "routing", "util", "model").containsAll(paquetes),
                "No debe haber paquetes ajenos a la arquitectura del broker: " + paquetes);

        List<Path> fuentes;
        try (Stream<Path> walk = Files.walk(RAIZ_MAIN)) {
            fuentes = walk.filter(p -> p.toString().endsWith(".java")).toList();
        }
        assertFalse(fuentes.isEmpty());

        for (Path archivo : fuentes) {
            String contenido = Files.readString(archivo, StandardCharsets.UTF_8);
            assertFalse(contenido.contains("import java.sql."), "No debe usar JDBC en " + archivo);
            assertFalse(contenido.contains("import javax.sql."), "No debe usar javax.sql en " + archivo);
            assertFalse(contenido.contains("org.mariadb"), "No debe importar MariaDB en " + archivo);
            assertFalse(contenido.contains("mx.uady.inventario.central"),
                    "No debe acoplarse a sistema-centralizado en " + archivo);
            assertFalse(contenido.contains("mx.uady.inventario.cliente"),
                    "No debe acoplarse a sistema-cliente en " + archivo);
        }
    }

    @Test
    @DisplayName("RNF-10 · El pom.xml del Broker no incluye dependencias de MariaDB ni JDBC")
    void pomSinDependenciaDeBaseDeDatos() throws IOException {
        String pom = Files.readString(Path.of("pom.xml"), StandardCharsets.UTF_8);
        assertFalse(pom.contains("mariadb-java-client"), "El broker no debe depender del conector MariaDB");
        assertFalse(pom.contains("sistema-centralizado"), "El broker no debe depender de sistema-centralizado");
        assertFalse(pom.contains("sistema-cliente"), "El broker no debe depender de sistema-cliente");
    }
}
