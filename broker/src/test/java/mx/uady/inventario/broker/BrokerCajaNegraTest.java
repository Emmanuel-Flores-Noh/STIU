package mx.uady.inventario.broker;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import mx.uady.inventario.broker.network.BrokerServer;
import mx.uady.inventario.broker.util.BitacoraBroker;
import mx.uady.inventario.broker.util.ConfiguracionBroker;
import mx.uady.inventario.common.contrato.EstadoRespuesta;
import mx.uady.inventario.common.contrato.Respuesta;
import mx.uady.inventario.common.contrato.Solicitud;
import mx.uady.inventario.common.error.CodigoError;
import mx.uady.inventario.common.json.GsonFactory;
import mx.uady.inventario.common.servicio.Operaciones;
import mx.uady.inventario.common.servicio.Servicios;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de caja negra por socket TCP del servidor Broker (CP-70 a CP-99).
 *
 * <p>Complementan las pruebas unitarias de cada paquete verificando el comportamiento
 * extremo a extremo de RF-44, RF-46, RF-47, RF-49, RF-54, RF-58 y los requisitos no
 * funcionales RNF-19, RNF-20, RNF-28 y RNF-31.</p>
 */
class BrokerCajaNegraTest {

    private static final Pattern FORMATO_LINEA_BROKER = Pattern.compile(
            "^\\[BROKER\\] \\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3} \\[[^\\]]+\\] "
                    + "id=\\S+ .+ -> .+ \\| (EXITO|ERROR .+) \\| \\d+ ms$");

    private static ConfiguracionBroker configRapida(int pool, int timeoutLecturaMs, int reintentos) {
        return new ConfiguracionBroker(0, pool, 1000, timeoutLecturaMs, reintentos, 20, 3, 5000);
    }

    private static Respuesta enviar(int puerto, Solicitud solicitud) throws IOException {
        return enviarLinea(puerto, GsonFactory.DEFAULT.toJson(solicitud));
    }

    private static Respuesta enviarLinea(int puerto, String linea) throws IOException {
        try (Socket socket = new Socket("127.0.0.1", puerto);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            socket.setSoTimeout(5000);
            out.println(linea);
            String respuestaJson = in.readLine();
            assertNotNull(respuestaJson, "El broker debe responder una linea JSON");
            return GsonFactory.DEFAULT.fromJson(respuestaJson, Respuesta.class);
        }
    }

    private static Solicitud solicitud(String id, String servicio, String operacion, JsonObject params) {
        return Solicitud.crear(id, servicio, operacion, params);
    }

    private static Respuesta registrarProveedor(int puertoBroker, String id, String servicio, int puertoProveedor)
            throws IOException {
        JsonObject params = new JsonObject();
        params.addProperty("servicio", servicio);
        params.addProperty("host", "127.0.0.1");
        params.addProperty("puerto", puertoProveedor);
        return enviar(puertoBroker, solicitud(id, Servicios.BROKER, Operaciones.REGISTRAR_PROVEEDOR, params));
    }

    private static ServerSocket iniciarProveedorEcho(java.util.function.Function<Solicitud, Respuesta> manejador)
            throws IOException {
        ServerSocket servidor = new ServerSocket(0);
        ExecutorService pool = Executors.newCachedThreadPool();
        Thread aceptor = new Thread(() -> {
            while (!servidor.isClosed()) {
                try {
                    Socket cliente = servidor.accept();
                    pool.submit(() -> {
                        try (cliente;
                             BufferedReader in = new BufferedReader(
                                     new InputStreamReader(cliente.getInputStream(), StandardCharsets.UTF_8));
                             PrintWriter out = new PrintWriter(
                                     cliente.getOutputStream(), true, StandardCharsets.UTF_8)) {
                            String linea = in.readLine();
                            if (linea != null) {
                                Solicitud sol = GsonFactory.DEFAULT.fromJson(linea, Solicitud.class);
                                Respuesta resp = manejador.apply(sol);
                                if (resp != null) {
                                    out.println(GsonFactory.DEFAULT.toJson(resp));
                                }
                            }
                        } catch (IOException ignored) {
                        }
                    });
                } catch (IOException e) {
                    break;
                }
            }
            pool.shutdownNow();
        }, "proveedor-prueba");
        aceptor.setDaemon(true);
        aceptor.start();
        return servidor;
    }

    @Test
    @DisplayName("RF-44 · El registro arranca vacío y se pierde al reiniciar el Broker")
    void registroEnMemoriaSePierdeAlReiniciar() throws Exception {
        BrokerServer primero = new BrokerServer(configRapida(4, 2000, 0));
        primero.iniciar();
        try {
            assertTrue(primero.getRegistro().getServicios().isEmpty(), "Debe arrancar sin servicios registrados");
            Respuesta alta = registrarProveedor(primero.getPuerto(), "reg-44", Servicios.GESTOR_TIENDAS, 6000);
            assertEquals(EstadoRespuesta.EXITO, alta.getEstado());
            assertEquals(1, primero.getRegistro().getServicios().size());
        } finally {
            primero.detener();
        }

        BrokerServer reiniciado = new BrokerServer(configRapida(4, 2000, 0));
        reiniciado.iniciar();
        try {
            assertTrue(reiniciado.getRegistro().getServicios().isEmpty());
            Respuesta consulta = enviar(reiniciado.getPuerto(),
                    solicitud("q-44", Servicios.GESTOR_TIENDAS, Operaciones.LISTAR_TIENDAS, new JsonObject()));
            assertEquals(EstadoRespuesta.ERROR, consulta.getEstado());
            assertEquals(CodigoError.SERVICIO_DESCONOCIDO, consulta.getCodigoError());
        } finally {
            reiniciado.detener();
        }
    }

    @Test
    @DisplayName("RF-46 · Atiende varias solicitudes en orden, ignora líneas vacías y cierra por inactividad")
    void multiplesSolicitudesEnMismaConexionYCierrePorInactividad() throws Exception {
        try (ServerSocket proveedor = iniciarProveedorEcho(
                sol -> Respuesta.exito(sol.getIdSolicitud(), new JsonPrimitive("ok-" + sol.getIdSolicitud())))) {
            BrokerServer broker = new BrokerServer(configRapida(4, 300, 0));
            broker.iniciar();
            try {
                registrarProveedor(broker.getPuerto(), "reg-46", Servicios.GESTOR_TIENDAS, proveedor.getLocalPort());

                try (Socket socket = new Socket("127.0.0.1", broker.getPuerto());
                     PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
                     BufferedReader in = new BufferedReader(
                             new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
                    socket.setSoTimeout(3000);

                    out.println("");
                    out.println("   ");
                    out.println(GsonFactory.DEFAULT.toJson(
                            solicitud("s-1", Servicios.GESTOR_TIENDAS, Operaciones.LISTAR_TIENDAS, new JsonObject())));
                    out.println("");
                    out.println(GsonFactory.DEFAULT.toJson(
                            solicitud("s-2", Servicios.GESTOR_TIENDAS, Operaciones.LISTAR_TIENDAS, new JsonObject())));

                    Respuesta r1 = GsonFactory.DEFAULT.fromJson(in.readLine(), Respuesta.class);
                    Respuesta r2 = GsonFactory.DEFAULT.fromJson(in.readLine(), Respuesta.class);

                    assertEquals("s-1", r1.getIdSolicitud());
                    assertEquals("ok-s-1", r1.getResultado().getAsString());
                    assertEquals("s-2", r2.getIdSolicitud());
                    assertEquals("ok-s-2", r2.getResultado().getAsString());

                    // Sin enviar mas datos, el Broker cierra la conexion tras el timeout de lectura (300 ms).
                    assertNull(in.readLine(), "La conexion inactiva debe cerrarse tras vencer el timeout");
                }
            } finally {
                broker.detener();
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"nombreServicio\":\"gestorTiendas\",\"nombreOperacion\":\"listarTiendas\"}",
            "{\"idSolicitud\":\"rf47-1\",\"nombreOperacion\":\"listarTiendas\"}",
            "{\"idSolicitud\":\"rf47-2\",\"nombreServicio\":\"gestorTiendas\"}",
            "{\"nombreServicio\":\"broker\",\"nombreOperacion\":\"registrarProveedor\",\"parametros\":{\"servicio\":\"s\",\"host\":\"127.0.0.1\",\"puerto\":6000}}",
            "{\"idSolicitud\":\"rf47-3\",\"nombreServicio\":\"broker\"}"
    })
    @DisplayName("RF-47 · Solicitud JSON sin idSolicitud, nombreServicio o nombreOperacion responde PARAMETROS_INVALIDOS")
    void solicitudSinCamposObligatoriosRespondeParametrosInvalidos(String jsonIncompleto) throws Exception {
        AtomicInteger llamadasProveedor = new AtomicInteger();
        try (ServerSocket proveedor = iniciarProveedorEcho(sol -> {
            llamadasProveedor.incrementAndGet();
            return Respuesta.exito(sol.getIdSolicitud(), new JsonPrimitive("ok"));
        })) {
            BrokerServer broker = new BrokerServer(configRapida(4, 2000, 0));
            broker.iniciar();
            try {
                registrarProveedor(broker.getPuerto(), "reg-47", Servicios.GESTOR_TIENDAS, proveedor.getLocalPort());

                Respuesta respuesta = enviarLinea(broker.getPuerto(), jsonIncompleto);

                assertEquals(EstadoRespuesta.ERROR, respuesta.getEstado());
                assertEquals(CodigoError.PARAMETROS_INVALIDOS, respuesta.getCodigoError());
                assertEquals(0, llamadasProveedor.get(), "No debe reenviar solicitudes incompletas al proveedor");
            } finally {
                broker.detener();
            }
        }
    }

    @Test
    @DisplayName("RF-49 · Una operación desconocida de un servicio de negocio se reenvía al proveedor")
    void operacionDesconocidaDeNegocioSeReenviaAlProveedor() throws Exception {
        try (ServerSocket proveedor = iniciarProveedorEcho(sol -> Respuesta.error(
                sol.getIdSolicitud(), CodigoError.OPERACION_NO_SOPORTADA, "Operacion desconocida en Sistema 1"))) {
            BrokerServer broker = new BrokerServer(configRapida(4, 2000, 0));
            broker.iniciar();
            try {
                registrarProveedor(broker.getPuerto(), "reg-49", Servicios.INVENTARIO, proveedor.getLocalPort());

                Respuesta resp = enviar(broker.getPuerto(),
                        solicitud("op-49", Servicios.INVENTARIO, "operacionInexistente", new JsonObject()));

                assertEquals(EstadoRespuesta.ERROR, resp.getEstado());
                assertEquals("op-49", resp.getIdSolicitud());
                assertEquals(CodigoError.OPERACION_NO_SOPORTADA, resp.getCodigoError());
                assertEquals("Operacion desconocida en Sistema 1", resp.getMensajeError());
            } finally {
                broker.detener();
            }
        }
    }

    @Test
    @DisplayName("RF-54 · 20 clientes simultáneos con pool de 16 hilos reciben su respuesta sin rechazo")
    void veinteClientesSimultaneosConPoolDeDieciseis() throws Exception {
        try (ServerSocket proveedor = iniciarProveedorEcho(sol -> {
            try {
                Thread.sleep(30);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return Respuesta.exito(sol.getIdSolicitud(), new JsonPrimitive("resp-" + sol.getIdSolicitud()));
        })) {
            BrokerServer broker = new BrokerServer(configRapida(16, 3000, 0));
            broker.iniciar();
            ExecutorService clientes = Executors.newFixedThreadPool(20);
            try {
                registrarProveedor(broker.getPuerto(), "reg-54", Servicios.GESTOR_TIENDAS, proveedor.getLocalPort());

                CountDownLatch arranque = new CountDownLatch(1);
                List<Callable<Respuesta>> tareas = new ArrayList<>();
                for (int i = 0; i < 20; i++) {
                    String id = "cli-" + i;
                    tareas.add(() -> {
                        arranque.await(2, TimeUnit.SECONDS);
                        return enviar(broker.getPuerto(),
                                solicitud(id, Servicios.GESTOR_TIENDAS, Operaciones.LISTAR_TIENDAS, new JsonObject()));
                    });
                }

                List<Future<Respuesta>> futuros = new ArrayList<>();
                for (Callable<Respuesta> tarea : tareas) {
                    futuros.add(clientes.submit(tarea));
                }
                arranque.countDown();

                for (int i = 0; i < 20; i++) {
                    Respuesta r = futuros.get(i).get(5, TimeUnit.SECONDS);
                    assertEquals(EstadoRespuesta.EXITO, r.getEstado());
                    assertEquals("cli-" + i, r.getIdSolicitud());
                    assertEquals("resp-cli-" + i, r.getResultado().getAsString());
                }
            } finally {
                clientes.shutdownNow();
                broker.detener();
            }
        }
    }

    @Test
    @DisplayName("RF-58 · Al detener el Broker deja de aceptar conexiones y permite concluir una solicitud en curso")
    void apagadoOrdenadoConcluyeSolicitudEnCurso() throws Exception {
        CountDownLatch proveedorRecibio = new CountDownLatch(1);
        try (ServerSocket proveedor = iniciarProveedorEcho(sol -> {
            proveedorRecibio.countDown();
            try {
                Thread.sleep(250);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return Respuesta.exito(sol.getIdSolicitud(), new JsonPrimitive("terminada"));
        })) {
            BrokerServer broker = new BrokerServer(configRapida(4, 3000, 0));
            broker.iniciar();
            int puertoBroker = broker.getPuerto();
            ExecutorService cliente = Executors.newSingleThreadExecutor();
            try {
                registrarProveedor(puertoBroker, "reg-58", Servicios.GESTOR_TIENDAS, proveedor.getLocalPort());

                Future<Respuesta> enCurso = cliente.submit(() -> enviar(puertoBroker,
                        solicitud("sol-58", Servicios.GESTOR_TIENDAS, Operaciones.LISTAR_TIENDAS, new JsonObject())));

                assertTrue(proveedorRecibio.await(2, TimeUnit.SECONDS), "La solicitud debe llegar al proveedor");

                broker.detener();

                Respuesta respuesta = enCurso.get(3, TimeUnit.SECONDS);
                assertEquals(EstadoRespuesta.EXITO, respuesta.getEstado());
                assertEquals("terminada", respuesta.getResultado().getAsString());
                assertFalse(broker.isActivo());
                assertThrows(IOException.class, () -> new Socket("127.0.0.1", puertoBroker));
            } finally {
                cliente.shutdownNow();
                if (broker.isActivo()) {
                    broker.detener();
                }
            }
        }
    }

    @Test
    @DisplayName("RNF-19 · La caída de un proveedor no afecta operaciones internas ni a otro proveedor activo")
    void caidaDeUnProveedorNoAfectaOtrosServiciosNiRegistro() throws Exception {
        int puertoCaido;
        try (ServerSocket temporal = new ServerSocket(0)) {
            puertoCaido = temporal.getLocalPort();
        }
        try (ServerSocket proveedorSano = iniciarProveedorEcho(
                sol -> Respuesta.exito(sol.getIdSolicitud(), new JsonPrimitive("sano-ok")))) {
            BrokerServer broker = new BrokerServer(configRapida(8, 1000, 0));
            broker.iniciar();
            try {
                registrarProveedor(broker.getPuerto(), "r-caido", Servicios.INVENTARIO, puertoCaido);
                registrarProveedor(broker.getPuerto(), "r-sano", Servicios.GESTOR_PRECIOS, proveedorSano.getLocalPort());

                Respuesta fallo = enviar(broker.getPuerto(),
                        solicitud("f-19", Servicios.INVENTARIO, Operaciones.LISTAR_INVENTARIO, new JsonObject()));
                assertEquals(EstadoRespuesta.ERROR, fallo.getEstado());

                Respuesta registroNuevo = registrarProveedor(
                        broker.getPuerto(), "r-nuevo", Servicios.GESTOR_TIENDAS, proveedorSano.getLocalPort());
                assertEquals(EstadoRespuesta.EXITO, registroNuevo.getEstado());

                Respuesta okOtro = enviar(broker.getPuerto(),
                        solicitud("ok-19", Servicios.GESTOR_PRECIOS, Operaciones.LISTAR_PRECIOS_PRODUCTO, new JsonObject()));
                assertEquals(EstadoRespuesta.EXITO, okOtro.getEstado());
                assertEquals("sano-ok", okOtro.getResultado().getAsString());
            } finally {
                broker.detener();
            }
        }
    }

    @Test
    @DisplayName("RNF-20 · Tras 100 solicitudes mal formadas seguidas el Broker responde con éxito a una válida")
    void cienSolicitudesMalFormadasSeguidasDeUnaValida() throws Exception {
        BrokerServer broker = new BrokerServer(configRapida(8, 2000, 0));
        broker.iniciar();
        try {
            try (Socket socket = new Socket("127.0.0.1", broker.getPuerto());
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
                 BufferedReader in = new BufferedReader(
                         new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
                socket.setSoTimeout(5000);
                for (int i = 0; i < 100; i++) {
                    out.println("{json-invalido-" + i);
                    Respuesta err = GsonFactory.DEFAULT.fromJson(in.readLine(), Respuesta.class);
                    assertEquals(EstadoRespuesta.ERROR, err.getEstado());
                    assertEquals(CodigoError.PARAMETROS_INVALIDOS, err.getCodigoError());
                }
            }

            Respuesta valida = registrarProveedor(broker.getPuerto(), "val-20", Servicios.GESTOR_TIENDAS, 6000);
            assertEquals(EstadoRespuesta.EXITO, valida.getEstado());
            assertTrue(broker.isActivo());
        } finally {
            broker.detener();
        }
    }

    @Test
    @DisplayName("RNF-28 · Una respuesta con idSolicitud distinto se rechaza y el cliente nunca la recibe")
    void respuestaConIdSolicitudDistintoSeRechaza() throws Exception {
        try (ServerSocket proveedorErroneo = iniciarProveedorEcho(
                sol -> Respuesta.exito("id-de-otro-cliente", new JsonPrimitive("dato-ajeno")))) {
            BrokerServer broker = new BrokerServer(configRapida(4, 1000, 1));
            broker.iniciar();
            try {
                registrarProveedor(broker.getPuerto(), "reg-28", Servicios.GESTOR_TIENDAS, proveedorErroneo.getLocalPort());

                Respuesta respuesta = enviar(broker.getPuerto(),
                        solicitud("id-propio-28", Servicios.GESTOR_TIENDAS, Operaciones.LISTAR_TIENDAS, new JsonObject()));

                assertEquals(EstadoRespuesta.ERROR, respuesta.getEstado());
                assertEquals("id-propio-28", respuesta.getIdSolicitud());
                assertEquals(CodigoError.ERROR_INTERNO, respuesta.getCodigoError());
                assertNull(respuesta.getResultado());
            } finally {
                broker.detener();
            }
        }
    }

    @Test
    @DisplayName("RNF-31 · 16 solicitudes simultáneas producen 16 líneas [BROKER] completas sin mezclarse")
    void bitacoraConDieciseisSolicitudesSimultaneasNoMezclaLineas() throws Exception {
        List<String> lineas = Collections.synchronizedList(new ArrayList<>());
        BitacoraBroker bitacora = new BitacoraBroker(lineas::add);

        try (ServerSocket proveedor = iniciarProveedorEcho(
                sol -> Respuesta.exito(sol.getIdSolicitud(), new JsonPrimitive("ok")))) {
            BrokerServer broker = new BrokerServer(configRapida(16, 3000, 0), bitacora);
            broker.iniciar();
            ExecutorService clientes = Executors.newFixedThreadPool(16);
            try {
                registrarProveedor(broker.getPuerto(), "reg-31", Servicios.GESTOR_TIENDAS, proveedor.getLocalPort());
                lineas.clear();

                CountDownLatch arranque = new CountDownLatch(1);
                List<Future<Respuesta>> futuros = new ArrayList<>();
                for (int i = 0; i < 16; i++) {
                    String id = "log-" + i;
                    futuros.add(clientes.submit(() -> {
                        arranque.await(2, TimeUnit.SECONDS);
                        return enviar(broker.getPuerto(),
                                solicitud(id, Servicios.GESTOR_TIENDAS, Operaciones.LISTAR_TIENDAS, new JsonObject()));
                    }));
                }
                arranque.countDown();

                for (Future<Respuesta> f : futuros) {
                    assertEquals(EstadoRespuesta.EXITO, f.get(5, TimeUnit.SECONDS).getEstado());
                }

                List<String> lineasBroker = lineas.stream()
                        .filter(l -> l.startsWith(BitacoraBroker.PREFIJO_SOLICITUD))
                        .toList();

                assertEquals(16, lineasBroker.size(), "Debe haber exactamente 16 lineas [BROKER]");
                for (String linea : lineasBroker) {
                    assertFalse(linea.contains("\n") || linea.contains("\r"), "Cada evento debe ocupar una sola linea");
                    assertTrue(FORMATO_LINEA_BROKER.matcher(linea).matches(),
                            "Linea fuera del formato de RF-55: " + linea);
                }
            } finally {
                clientes.shutdownNow();
                broker.detener();
            }
        }
    }
}
