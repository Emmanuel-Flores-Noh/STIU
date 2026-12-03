package mx.uady.inventario.central;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RNF-36: el {@code docker-compose.yml} del proyecto y la pila de la prueba con Docker montan
 * el directorio de los QR del Sistema 1 sobre el mismo volumen {@code qr_storage}.
 *
 * <p>Así, lo que demuestra {@link QrStoragePersistenciaDockerTest} con su pila de prueba vale
 * también para la configuración real. Es una lectura de texto, sin Docker: corre con {@code mvn test}.</p>
 */
class DockerComposeQrStorageTest {

    private static final String MONTAJE = "- qr_storage:/app/storage/qr";
    private static final String QR_DIR = "QR_DIR: /app/storage/qr";

    @Test
    @Tag("RNF-36")
    @DisplayName("RNF-36 · docker-compose.yml monta /app/storage/qr del Sistema 1 en el volumen qr_storage")
    void elComposeRealMontaLosQrEnElVolumen() throws IOException {
        verificar(Path.of("..", "docker-compose.yml"));
    }

    @Test
    @Tag("RNF-36")
    @DisplayName("RNF-36 · La pila de la prueba con Docker usa el mismo montaje que docker-compose.yml")
    void laPilaDePruebaUsaElMismoMontaje() throws IOException {
        verificar(Path.of("src", "test", "resources", "docker", "rnf36-compose.yml"));
    }

    private static void verificar(Path compose) throws IOException {
        List<String> lineas = Files.readAllLines(compose, StandardCharsets.UTF_8);
        List<String> servicio = bloqueDeServicio(lineas, "sistema-centralizado");

        assertTrue(servicio.stream().anyMatch(l -> l.strip().equals(MONTAJE)),
                compose + ": el servicio sistema-centralizado debe montar " + MONTAJE);
        assertTrue(servicio.stream().anyMatch(l -> l.strip().equals(QR_DIR)),
                compose + ": QR_DIR debe apuntar a la carpeta montada en el volumen");
        assertTrue(bloqueRaiz(lineas, "volumes").stream().anyMatch(l -> l.strip().equals("qr_storage:")),
                compose + ": el volumen qr_storage debe declararse en la sección volumes");
    }

    /** Líneas del servicio indicado dentro de {@code services:} (indentación de 2 espacios). */
    private static List<String> bloqueDeServicio(List<String> lineas, String nombre) {
        return bloque(bloqueRaiz(lineas, "services"), "  " + nombre + ":", 2);
    }

    /** Líneas de una sección de primer nivel del YAML ({@code services:}, {@code volumes:}). */
    private static List<String> bloqueRaiz(List<String> lineas, String seccion) {
        return bloque(lineas, seccion + ":", 0);
    }

    /** Líneas que siguen a {@code encabezado} mientras estén más indentadas que él. */
    private static List<String> bloque(List<String> lineas, String encabezado, int sangria) {
        List<String> resultado = new ArrayList<>();
        boolean dentro = false;
        for (String linea : lineas) {
            if (!dentro) {
                dentro = linea.equals(encabezado);
                continue;
            }
            boolean vaciaOComentario = linea.isBlank() || linea.strip().startsWith("#");
            if (!vaciaOComentario && sangriaDe(linea) <= sangria) {
                break;
            }
            resultado.add(linea);
        }
        return resultado;
    }

    private static int sangriaDe(String linea) {
        int i = 0;
        while (i < linea.length() && linea.charAt(i) == ' ') {
            i++;
        }
        return i;
    }
}
