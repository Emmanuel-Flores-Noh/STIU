package mx.uady.inventario.central.network;

import mx.uady.inventario.central.controller.AppContext;
import mx.uady.inventario.central.service.QrService;
import mx.uady.inventario.central.util.ConfiguracionBD;
import mx.uady.inventario.common.contrato.EstadoRespuesta;
import mx.uady.inventario.common.contrato.Respuesta;
import mx.uady.inventario.common.contrato.Solicitud;
import mx.uady.inventario.common.error.CodigoError;
import mx.uady.inventario.common.json.GsonFactory;
import mx.uady.inventario.common.servicio.Operaciones;
import mx.uady.inventario.common.servicio.Servicios;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RNF-18: el servicio de red del Sistema 1 arranca y escucha aunque MariaDB no esté disponible,
 * y responde ERROR_INTERNO en lugar de terminar.
 *
 * <p>Arma el servidor como {@code Main}, con los servicios JDBC reales apuntando a un puerto
 * donde no escucha ninguna base de datos.</p>
 */
class ServicioSinBaseDeDatosTest {

    @TempDir
    Path directorioQr;

    @Test
    @Tag("RNF-18")
    @Tag("RF-24")
    @Tag("RNF-27")
    @DisplayName("RNF-18 · Sin MariaDB el servicio escucha, responde ERROR_INTERNO y sigue atendiendo")
    void sinBaseDeDatosRespondeErrorInternoYSigueAtendiendo() throws Exception {
        String usuario = "usuario-" + UUID.randomUUID();
        String contrasena = UUID.randomUUID().toString();
        ConfiguracionBD sinServidor = new ConfiguracionBD(
                "127.0.0.1", puertoSinServidor(), "almacenes_uady", usuario, contrasena);
        AppContext contexto = AppContext.jdbc(sinServidor, directorioQr);
        ServidorServicio servidor = new ServidorServicio(0, 2, DespachadorSolicitudes.estandar(
                contexto.ventaService(), contexto.consultasVenta(), contexto.mercanciaService(),
                contexto.productoService(), new QrService(directorioQr)));

        // Arrancar no consulta la base de datos: el puerto queda abierto.
        servidor.iniciar();
        try {
            // Dos solicitudes seguidas: la segunda demuestra que el servicio sigue vivo.
            for (int i = 1; i <= 2; i++) {
                Respuesta respuesta = enviar(servidor.getPuerto(), Solicitud.crear(
                        "rnf18-" + i, Servicios.GESTOR_TIENDAS, Operaciones.LISTAR_TIENDAS, null));

                assertEquals("rnf18-" + i, respuesta.getIdSolicitud());
                assertEquals(EstadoRespuesta.ERROR, respuesta.getEstado());
                assertEquals(CodigoError.ERROR_INTERNO, respuesta.getCodigoError());
                // RNF-27: el mensaje no revela credenciales.
                String mensaje = respuesta.getMensajeError();
                assertFalse(mensaje.contains(contrasena), "El mensaje no debe incluir la contraseña");
                assertFalse(mensaje.contains(usuario), "El mensaje no debe incluir el usuario");
            }
            assertTrue(servidor.isActivo());
        } finally {
            servidor.detener();
        }
    }

    /** Puerto local libre: se abre y se cierra un socket para que nadie escuche ahí. */
    private static int puertoSinServidor() throws Exception {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    private static Respuesta enviar(int puerto, Solicitud solicitud) throws Exception {
        try (Socket socket = new Socket("localhost", puerto);
             PrintWriter salida = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            socket.setSoTimeout(30_000);
            salida.println(GsonFactory.DEFAULT.toJson(solicitud));
            return GsonFactory.DEFAULT.fromJson(entrada.readLine(), Respuesta.class);
        }
    }
}
