package mx.uady.inventario.central;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.InspectContainerResponse;
import com.google.gson.JsonObject;
import mx.uady.inventario.common.contrato.EstadoRespuesta;
import mx.uady.inventario.common.contrato.Respuesta;
import mx.uady.inventario.common.contrato.Solicitud;
import mx.uady.inventario.common.json.GsonFactory;
import mx.uady.inventario.common.servicio.Operaciones;
import mx.uady.inventario.common.servicio.Servicios;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.ComposeContainer;
import org.testcontainers.containers.Container;
import org.testcontainers.containers.ContainerState;
import org.testcontainers.containers.wait.strategy.Wait;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RNF-36: los PNG de los QR persisten en el volumen {@code qr_storage} tras reiniciar el contenedor.
 *
 * <p>Levanta MariaDB y el Sistema 1 con {@code src/test/resources/docker/rnf36-compose.yml}, que usa
 * la misma imagen y el mismo volumen que {@code docker-compose.yml} (la equivalencia del montaje la
 * comprueba {@link DockerComposeQrStorageTest}). Pide el QR de una unidad del seed, que el servicio
 * genera porque aún no existe (RF-22), reinicia el contenedor y verifica que el archivo sigue ahí
 * sin regenerarse.</p>
 *
 * <p>Requiere Docker en ejecución: {@code mvn -Pdocker test}. La primera ejecución construye la
 * imagen y puede tardar varios minutos.</p>
 */
@Tag("docker")
class QrStoragePersistenciaDockerTest {

    private static final String SERVICIO = "sistema-centralizado";
    private static final int PUERTO = 6000;
    private static final String SERIE = "SN-UADY-0001";
    private static final String ARCHIVO = "/app/storage/qr/" + SERIE + ".png";

    private static ComposeContainer pila;

    @BeforeAll
    static void levantarPila() {
        pila = new ComposeContainer(new File("src/test/resources/docker/rnf36-compose.yml"))
                .withBuild(true)
                // Contraseñas desechables por ejecución: no hay credenciales escritas en el código (RNF-27).
                .withEnv("DB_ROOT_PASSWORD", UUID.randomUUID().toString())
                .withEnv("DB_PASSWORD", UUID.randomUUID().toString())
                .withRemoveVolumes(true)
                // Borra al terminar la imagen construida (nombre aleatorio por ejecución) para no
                // acumular una copia en cada corrida; mariadb y las imágenes base se conservan.
                .withRemoveImages(ComposeContainer.RemoveImages.LOCAL)
                .withExposedService(SERVICIO, PUERTO,
                        Wait.forListeningPort().withStartupTimeout(Duration.ofMinutes(10)));
        pila.start();
    }

    @AfterAll
    static void bajarPila() {
        if (pila != null) {
            pila.stop();
        }
    }

    @Test
    @Tag("RNF-36")
    @Tag("RF-22")
    @DisplayName("RNF-36 · El PNG del QR sigue en el volumen qr_storage tras reiniciar el contenedor")
    void elQrPersisteTrasReiniciarElContenedor() throws Exception {
        ContainerState contenedor = pila.getContainerByServiceName(SERVICIO).orElseThrow();
        DockerClient docker = DockerClientFactory.instance().client();

        // El directorio de los QR es el volumen con nombre qr_storage, no una carpeta de la imagen.
        InspectContainerResponse inspeccion = docker.inspectContainerCmd(contenedor.getContainerId()).exec();
        assertTrue(inspeccion.getMounts().stream().anyMatch(m ->
                        "/app/storage/qr".equals(m.getDestination().getPath())
                                && m.getName() != null && m.getName().endsWith("_qr_storage")),
                "/app/storage/qr debe estar montado sobre el volumen qr_storage");

        // 1. El QR no existe todavía: obtenerQr lo genera y lo guarda en el volumen.
        String pngAntes = obtenerQr();
        String fechaAntes = fechaModificacion(contenedor);

        // 2. Reinicio del contenedor (equivale a docker compose restart sistema-centralizado).
        docker.restartContainerCmd(contenedor.getContainerId()).withTimeout(10).exec();
        esperarServicio();

        // 3. El archivo sigue ahí sin regenerarse y el servicio devuelve la misma imagen.
        assertEquals(fechaAntes, fechaModificacion(contenedor),
                "El PNG no debe regenerarse: debe ser el mismo archivo de antes del reinicio");
        assertEquals(pngAntes, obtenerQr(), "El QR devuelto tras el reinicio debe ser el mismo");
    }

    private static String fechaModificacion(ContainerState contenedor) throws Exception {
        Container.ExecResult resultado = contenedor.execInContainer("stat", "-c", "%Y", ARCHIVO);
        assertEquals(0, resultado.getExitCode(), "El archivo " + ARCHIVO + " debe existir: " + resultado.getStderr());
        return resultado.getStdout().strip();
    }

    private static String obtenerQr() throws Exception {
        JsonObject parametros = new JsonObject();
        parametros.addProperty("numero_serie", SERIE);
        Respuesta respuesta = enviar(Solicitud.crear(
                "rnf36-" + UUID.randomUUID(), Servicios.INVENTARIO, Operaciones.OBTENER_QR, parametros));
        assertEquals(EstadoRespuesta.EXITO, respuesta.getEstado(), "obtenerQr debe responder con éxito");
        return respuesta.getResultado().getAsJsonObject().get("pngBase64").getAsString();
    }

    /** Espera a que el servicio vuelva a atender tras el reinicio. */
    private static void esperarServicio() throws InterruptedException {
        long limite = System.nanoTime() + Duration.ofMinutes(2).toNanos();
        while (System.nanoTime() < limite) {
            try {
                obtenerQr();
                return;
            } catch (Exception | AssertionError todaviaArrancando) {
                Thread.sleep(1_000);
            }
        }
        throw new AssertionError("El Sistema 1 no volvió a responder tras el reinicio");
    }

    private static Respuesta enviar(Solicitud solicitud) throws Exception {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(
                    pila.getServiceHost(SERVICIO, PUERTO), pila.getServicePort(SERVICIO, PUERTO)), 5_000);
            socket.setSoTimeout(15_000);
            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            salida.println(GsonFactory.DEFAULT.toJson(solicitud));
            String linea = entrada.readLine();
            if (linea == null) {
                throw new IllegalStateException("El Sistema 1 cerró la conexión sin responder");
            }
            return GsonFactory.DEFAULT.fromJson(linea, Respuesta.class);
        }
    }
}
