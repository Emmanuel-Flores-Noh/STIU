package mx.uady.inventario.broker;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import mx.uady.inventario.broker.network.BrokerServer;
import mx.uady.inventario.broker.util.BitacoraBroker;
import mx.uady.inventario.broker.util.ConfiguracionBroker;
import mx.uady.inventario.common.contrato.EstadoRespuesta;
import mx.uady.inventario.common.contrato.Respuesta;
import mx.uady.inventario.common.contrato.Solicitud;
import mx.uady.inventario.common.json.GsonFactory;
import mx.uady.inventario.common.servicio.Operaciones;
import mx.uady.inventario.common.servicio.Servicios;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de rendimiento del Broker conforme a RNF-03 y RNF-04.
 *
 * <p>Mide la latencia de {@code gestorTiendas.listarTiendas} (1,000 solicitudes)
 * directo contra un proveedor TCP local y a través del {@link BrokerServer}, tanto con
 * 1 cliente secuencial como con 20 clientes simultáneos.</p>
 */
class BrokerRendimientoTest {

    private static final int SOLICITUDES = 1000;
    private static final int CLIENTES_CONCURRENTES = 20;
    private static final int CALENTAMIENTO = 150;

    private static JsonArray catalogoTiendasEjemplo() {
        JsonArray tiendas = new JsonArray();
        for (int i = 1; i <= 3; i++) {
            JsonObject tienda = new JsonObject();
            tienda.addProperty("idTienda", i);
            tienda.addProperty("nombre", "Tienda UADY " + i);
            tienda.addProperty("direccion", "Calle " + (50 + i) + " Centro");
            tiendas.add(tienda);
        }
        return tiendas;
    }

    private static ServerSocket iniciarProveedorTiendas(JsonArray tiendas) throws IOException {
        ServerSocket servidor = new ServerSocket(0);
        ExecutorService pool = Executors.newFixedThreadPool(16);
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
                                Respuesta resp = Respuesta.exito(sol.getIdSolicitud(), tiendas);
                                out.println(GsonFactory.DEFAULT.toJson(resp));
                            }
                        } catch (IOException ignored) {
                        }
                    });
                } catch (IOException e) {
                    break;
                }
            }
            pool.shutdownNow();
        }, "proveedor-rendimiento");
        aceptor.setDaemon(true);
        aceptor.start();
        return servidor;
    }

    private static double enviarYMedirMillis(String host, int puerto, String id) throws IOException {
        Solicitud solicitud = Solicitud.crear(id, Servicios.GESTOR_TIENDAS, Operaciones.LISTAR_TIENDAS, new JsonObject());
        String json = GsonFactory.DEFAULT.toJson(solicitud);
        long inicio = System.nanoTime();
        try (Socket socket = new Socket(host, puerto);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            socket.setSoTimeout(10_000);
            out.println(json);
            String linea = in.readLine();
            long fin = System.nanoTime();
            assertNotNull(linea, "La respuesta no debe ser nula");
            Respuesta resp = GsonFactory.DEFAULT.fromJson(linea, Respuesta.class);
            assertEquals(EstadoRespuesta.EXITO, resp.getEstado(), "La solicitud debe responder EXITO");
            assertEquals(id, resp.getIdSolicitud(), "Debe corresponder al idSolicitud enviado");
            return (fin - inicio) / 1_000_000.0;
        }
    }

    private static double[] medirSecuencial(String host, int puerto, int cantidad, String prefijo) throws IOException {
        for (int i = 0; i < CALENTAMIENTO; i++) {
            enviarYMedirMillis(host, puerto, prefijo + "-warm-" + i);
        }
        double[] muestras = new double[cantidad];
        for (int i = 0; i < cantidad; i++) {
            muestras[i] = enviarYMedirMillis(host, puerto, prefijo + "-" + i);
        }
        return muestras;
    }

    private static double[] medirConcurrente(String host, int puerto, int totalSolicitudes, int clientes, String prefijo)
            throws Exception {
        int porCliente = totalSolicitudes / clientes;
        ExecutorService pool = Executors.newFixedThreadPool(clientes);
        CountDownLatch arranque = new CountDownLatch(1);
        List<Callable<double[]>> tareas = new ArrayList<>();
        for (int c = 0; c < clientes; c++) {
            int idxCliente = c;
            tareas.add(() -> {
                arranque.await(5, TimeUnit.SECONDS);
                double[] locales = new double[porCliente];
                for (int i = 0; i < porCliente; i++) {
                    locales[i] = enviarYMedirMillis(host, puerto, prefijo + "-c" + idxCliente + "-" + i);
                }
                return locales;
            });
        }
        try {
            List<Future<double[]>> futuros = new ArrayList<>();
            for (Callable<double[]> t : tareas) {
                futuros.add(pool.submit(t));
            }
            arranque.countDown();

            double[] todas = new double[totalSolicitudes];
            int pos = 0;
            for (Future<double[]> f : futuros) {
                double[] parcial = f.get(60, TimeUnit.SECONDS);
                System.arraycopy(parcial, 0, todas, pos, parcial.length);
                pos += parcial.length;
            }
            return todas;
        } finally {
            pool.shutdownNow();
        }
    }

    private static Estadisticas resumir(double[] muestras) {
        double[] ordenadas = muestras.clone();
        Arrays.sort(ordenadas);
        double suma = 0;
        for (double v : ordenadas) {
            suma += v;
        }
        double promedio = suma / ordenadas.length;
        double mediana = ordenadas[ordenadas.length / 2];
        double p95 = ordenadas[(int) Math.ceil(ordenadas.length * 0.95) - 1];
        return new Estadisticas(promedio, mediana, p95);
    }

    private record Estadisticas(double promedio, double mediana, double p95) {
    }

    private static void registrarEnBroker(int puertoBroker, int puertoProveedor) throws IOException {
        JsonObject params = new JsonObject();
        params.addProperty("servicio", Servicios.GESTOR_TIENDAS);
        params.addProperty("host", "127.0.0.1");
        params.addProperty("puerto", puertoProveedor);
        Solicitud reg = Solicitud.crear("reg-perf", Servicios.BROKER, Operaciones.REGISTRAR_PROVEEDOR, params);
        try (Socket socket = new Socket("127.0.0.1", puertoBroker);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            out.println(GsonFactory.DEFAULT.toJson(reg));
            Respuesta resp = GsonFactory.DEFAULT.fromJson(in.readLine(), Respuesta.class);
            assertEquals(EstadoRespuesta.EXITO, resp.getEstado());
        }
    }

    @Test
    @DisplayName("RNF-03, RNF-04 · Mediana < 10 ms y sobrecosto < 2 ms (1 cliente) y < 100 ms p95 (20 clientes)")
    void latenciaYSobrecostoDelBroker() throws Exception {
        try (ServerSocket proveedor = iniciarProveedorTiendas(catalogoTiendasEjemplo())) {
            ConfiguracionBroker config = new ConfiguracionBroker(0, 16, 2000, 5000, 2, 200, 3, 30000);
            BrokerServer broker = new BrokerServer(config, new BitacoraBroker(linea -> {}));
            broker.iniciar();
            try {
                registrarEnBroker(broker.getPuerto(), proveedor.getLocalPort());

                Estadisticas directo1 = resumir(medirSecuencial("127.0.0.1", proveedor.getLocalPort(), SOLICITUDES, "d1"));
                Estadisticas broker1 = resumir(medirSecuencial("127.0.0.1", broker.getPuerto(), SOLICITUDES, "b1"));
                double sobrecostoPromedio1 = broker1.promedio() - directo1.promedio();

                Estadisticas directo20 = resumir(
                        medirConcurrente("127.0.0.1", proveedor.getLocalPort(), SOLICITUDES, CLIENTES_CONCURRENTES, "d20"));
                Estadisticas broker20 = resumir(
                        medirConcurrente("127.0.0.1", broker.getPuerto(), SOLICITUDES, CLIENTES_CONCURRENTES, "b20"));
                double sobrecostoP95_20 = broker20.p95() - directo20.p95();

                System.out.printf(Locale.US,
                        "[RNF-03/04 LOCAL] 1 cliente -> directo avg=%.2f ms (med=%.2f ms), broker avg=%.2f ms (med=%.2f ms), sobrecosto avg=+%.2f ms%n",
                        directo1.promedio(), directo1.mediana(), broker1.promedio(), broker1.mediana(), sobrecostoPromedio1);
                System.out.printf(Locale.US,
                        "[RNF-04 LOCAL] 20 clientes -> directo p95=%.2f ms (med=%.2f ms), broker p95=%.2f ms (med=%.2f ms), sobrecosto p95=+%.2f ms%n",
                        directo20.p95(), directo20.mediana(), broker20.p95(), broker20.mediana(), sobrecostoP95_20);

                assertTrue(broker1.mediana() < 10.0,
                        "RNF-03: la mediana por el Broker debe ser < 10 ms, fue " + broker1.mediana() + " ms");
                assertTrue(sobrecostoPromedio1 < 2.0,
                        "RNF-04 (1 cliente): el sobrecosto promedio debe ser < 2 ms, fue " + sobrecostoPromedio1 + " ms");
                assertTrue(sobrecostoP95_20 < 100.0,
                        "RNF-04 (20 clientes): el sobrecosto en p95 debe ser < 100 ms, fue " + sobrecostoP95_20 + " ms");
            } finally {
                broker.detener();
            }
        }
    }
}
