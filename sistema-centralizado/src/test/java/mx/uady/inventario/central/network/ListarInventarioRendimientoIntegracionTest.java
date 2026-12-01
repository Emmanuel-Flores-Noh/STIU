package mx.uady.inventario.central.network;

import mx.uady.inventario.central.controller.AppContext;
import mx.uady.inventario.central.repository.ProveedorConexion;
import mx.uady.inventario.central.service.QrService;
import mx.uady.inventario.central.util.ConfiguracionBD;
import mx.uady.inventario.common.contrato.EstadoRespuesta;
import mx.uady.inventario.common.contrato.Respuesta;
import mx.uady.inventario.common.contrato.Solicitud;
import mx.uady.inventario.common.json.GsonFactory;
import mx.uady.inventario.common.servicio.Operaciones;
import mx.uady.inventario.common.servicio.Servicios;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RNF-01: {@code listarInventario} responde en menos de 2 s con 1,000 unidades registradas.
 *
 * <p>Usa el servidor TCP y los servicios JDBC reales contra MariaDB, igual que en producción.
 * Las 1,000 unidades se crean bajo un producto propio de la prueba y se borran al terminar,
 * sin tocar los datos iniciales.</p>
 */
@Tag("mariadb")
class ListarInventarioRendimientoIntegracionTest {

    private static final int UNIDADES = 1_000;
    private static final int EJECUCIONES = 10;
    private static final long LIMITE_MS = 2_000;

    private final ProveedorConexion conexiones = ProveedorConexion.de(ConfiguracionBD.desdeEntorno());
    private final String prefijo = "PRUEBA-RNF01-" + UUID.randomUUID().toString().substring(0, 8);
    private int idProducto;
    private ServidorServicio servidor;

    @TempDir
    Path directorioQr;

    @BeforeEach
    void cargarUnidadesYArrancarServidor() throws SQLException {
        idProducto = crearProducto();
        insertarUnidades();

        AppContext contexto = AppContext.jdbc(ConfiguracionBD.desdeEntorno(), directorioQr);
        DespachadorSolicitudes despachador = DespachadorSolicitudes.estandar(
                contexto.ventaService(), contexto.consultasVenta(), contexto.mercanciaService(),
                contexto.productoService(), new QrService(directorioQr));
        servidor = new ServidorServicio(0, 4, despachador);
        servidor.iniciar();
    }

    @AfterEach
    void borrarDatosDePrueba() throws SQLException {
        if (servidor != null) {
            servidor.detener();
        }
        try (Connection c = conexiones.abrir()) {
            for (String sql : new String[] {
                    "DELETE FROM mercancia WHERE id_producto = ?",
                    "DELETE FROM productos WHERE id_producto = ?"}) {
                try (PreparedStatement s = c.prepareStatement(sql)) {
                    s.setInt(1, idProducto);
                    s.executeUpdate();
                }
            }
        }
    }

    @Test
    @Tag("RNF-01")
    @Tag("RF-21")
    @DisplayName("RNF-01 · listarInventario responde en menos de 2 s con 1,000 unidades en 10 ejecuciones")
    void listarInventarioRespondeEnMenosDeDosSegundos() throws Exception {
        for (int i = 1; i <= EJECUCIONES; i++) {
            long inicio = System.nanoTime();
            Respuesta respuesta = enviar(Solicitud.crear(
                    "rnf01-" + i, Servicios.INVENTARIO, Operaciones.LISTAR_INVENTARIO, null));
            long transcurridoMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - inicio);
            // Queda en el reporte de Surefire como evidencia del resultado obtenido.
            System.out.printf("RNF-01 · Ejecución %d: %d ms%n", i, transcurridoMs);

            assertEquals(EstadoRespuesta.EXITO, respuesta.getEstado(), "Ejecución " + i);
            assertTrue(respuesta.getResultado().getAsJsonArray().size() >= UNIDADES,
                    "La respuesta debe incluir al menos las " + UNIDADES + " unidades de la prueba");
            assertTrue(transcurridoMs < LIMITE_MS,
                    "Ejecución " + i + " tardó " + transcurridoMs + " ms; el límite es " + LIMITE_MS + " ms");
        }
    }

    private Respuesta enviar(Solicitud solicitud) throws Exception {
        try (Socket socket = new Socket("localhost", servidor.getPuerto());
             PrintWriter salida = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            socket.setSoTimeout(10_000);
            salida.println(GsonFactory.DEFAULT.toJson(solicitud));
            return GsonFactory.DEFAULT.fromJson(entrada.readLine(), Respuesta.class);
        }
    }

    private int crearProducto() throws SQLException {
        try (Connection c = conexiones.abrir();
             PreparedStatement s = c.prepareStatement(
                     "INSERT INTO productos (nombre, precio_actual) VALUES (?, ?)",
                     PreparedStatement.RETURN_GENERATED_KEYS)) {
            s.setString(1, prefijo + " Producto");
            s.setBigDecimal(2, new BigDecimal("100.00"));
            s.executeUpdate();
            try (ResultSet k = s.getGeneratedKeys()) {
                k.next();
                return k.getInt(1);
            }
        }
    }

    /** Inserta las unidades en un solo lote para que la preparación no domine el tiempo de la prueba. */
    private void insertarUnidades() throws SQLException {
        try (Connection c = conexiones.abrir();
             PreparedStatement s = c.prepareStatement(
                     "INSERT INTO mercancia (numero_serie, id_producto, estado) VALUES (?, ?, 'EN_ALMACEN')")) {
            for (int i = 0; i < UNIDADES; i++) {
                s.setString(1, prefijo + "-" + i);
                s.setInt(2, idProducto);
                s.addBatch();
            }
            s.executeBatch();
        }
    }
}
