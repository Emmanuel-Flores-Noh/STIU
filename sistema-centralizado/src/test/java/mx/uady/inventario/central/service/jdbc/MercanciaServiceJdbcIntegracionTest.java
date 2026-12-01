package mx.uady.inventario.central.service.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;

import mx.uady.inventario.central.service.AccesoDatosException;
import mx.uady.inventario.central.service.NegocioException;
import mx.uady.inventario.central.service.QrService;
import mx.uady.inventario.central.service.SerieDuplicadaException;
import mx.uady.inventario.central.service.ValidacionException;
import mx.uady.inventario.common.modelo.EstadoMercancia;
import mx.uady.inventario.common.modelo.Mercancia;

/** Requiere MariaDB con el esquema y las variables {@code DB_*}; no modifica los datos del seed. */
@Tag("mariadb")
@EnabledIfEnvironmentVariable(named = "DB_PASSWORD", matches = ".+",
        disabledReason = "Requiere MariaDB real y las variables DB_* definidas")
class MercanciaServiceJdbcIntegracionTest {

    private static final String UNIDADES = "SELECT COUNT(*) FROM mercancia WHERE id_producto = ?";

    @TempDir
    Path directorioQr;

    private final BaseDatosDePrueba base = new BaseDatosDePrueba();
    private MercanciaServiceJdbc servicio;
    private int idProducto;

    @BeforeEach
    void preparar() throws SQLException {
        servicio = new MercanciaServiceJdbc(base.conexiones, new QrService(directorioQr));
        idProducto = base.crearProducto("Proyector", "12500.50");
    }

    @AfterEach
    void limpiar() throws SQLException {
        base.close();
    }

    private String serie(String sufijo) {
        return base.prefijo + "-" + sufijo;
    }

    @Test
    @Tag("RF-06")
    @Tag("RF-08")
    @Tag("RF-10")
    @DisplayName("RF-06, RF-08, RF-10 · Registra la unidad en almacén y guarda la ruta del QR")
    void registraLaUnidadEnAlmacenYGuardaLaRutaDelQr() throws SQLException {
        Mercancia unidad = servicio.registrar(idProducto, "  " + serie("A") + " ");

        assertEquals(serie("A"), unidad.numeroSerie());
        assertEquals(EstadoMercancia.EN_ALMACEN, unidad.estado());
        assertEquals(directorioQr.resolve(serie("A") + ".png").toString(), unidad.rutaQr());
        assertTrue(Files.isRegularFile(Path.of(unidad.rutaQr())));
        assertEquals(unidad.rutaQr(), base.rutaQrEnBase(serie("A")));
    }

    @Test
    @Tag("RF-07")
    @DisplayName("RF-07 · Rechaza una serie duplicada sin importar mayúsculas")
    void rechazaUnaSerieDuplicadaSinImportarMayusculas() throws SQLException {
        servicio.registrar(idProducto, serie("B"));

        assertThrows(SerieDuplicadaException.class,
                () -> servicio.registrar(idProducto, serie("B").toLowerCase()));
        assertEquals(1, base.contar(UNIDADES, idProducto));
    }

    @Test
    @Tag("RF-06")
    @Tag("RNF-16")
    @DisplayName("RF-06, RNF-16 · Si falla el QR se deshace el registro")
    void siFallaElQrSeDeshaceElRegistro() throws Exception {
        Path noEsCarpeta = Files.createFile(directorioQr.resolve("ocupado"));
        MercanciaServiceJdbc conQrRoto = new MercanciaServiceJdbc(base.conexiones, new QrService(noEsCarpeta));

        assertThrows(AccesoDatosException.class, () -> conQrRoto.registrar(idProducto, serie("C")));

        assertEquals(0, base.contar(UNIDADES, idProducto), "La unidad debió deshacerse con el rollback");
    }

    @Test
    @Tag("RF-10")
    @Tag("RNF-26")
    @Tag("RNF-30")
    @DisplayName("RF-10, RNF-26 · La serie ../x se rechaza sin guardar la unidad ni escribir archivos")
    void laSerieConRutaRelativaSeRechazaSinGuardarNada() throws Exception {
        ValidacionException error = assertThrows(ValidacionException.class,
                () -> servicio.registrar(idProducto, "../x"));

        assertEquals("El número de serie contiene una ruta no válida.", error.getMessage());
        assertEquals(0, base.contar(UNIDADES, idProducto));
        // ../x.png caería en el padre del directorio de QR: no debe existir ahí ni dentro.
        assertFalse(Files.exists(directorioQr.resolveSibling("x.png")));
        try (Stream<Path> archivos = Files.list(directorioQr)) {
            assertEquals(0, archivos.count());
        }
    }

    @Test
    @Tag("RF-06")
    @DisplayName("RF-06 · Rechaza un producto inexistente")
    void rechazaUnProductoInexistente() {
        assertThrows(NegocioException.class, () -> servicio.registrar(Integer.MAX_VALUE, serie("D")));
    }

    @Test
    @Tag("RF-11")
    @DisplayName("RF-11 · Asegurar QR genera y guarda la ruta de una unidad sin QR")
    void asegurarQrGeneraYGuardaLaRutaDeUnaUnidadSinQr() throws SQLException {
        insertarSinQr(serie("E"));
        assertNull(base.rutaQrEnBase(serie("E")));

        Mercancia conQr = servicio.asegurarQr(serie("E"));

        assertTrue(Files.isRegularFile(Path.of(conQr.rutaQr())));
        assertEquals(conQr.rutaQr(), base.rutaQrEnBase(serie("E")));
        assertEquals(conQr, servicio.asegurarQr(serie("E")), "Si el PNG existe no debe regenerarse");
    }

    @Test
    @Tag("RF-09")
    @DisplayName("RF-09 · Lista filtrando por producto y estado")
    void listaFiltrandoPorProductoYEstado() throws SQLException {
        servicio.registrar(idProducto, serie("F"));
        insertarSinQr(serie("G"));
        try (Connection c = base.conexiones.abrir();
             PreparedStatement s = c.prepareStatement(
                     "UPDATE mercancia SET estado = 'VENDIDO' WHERE numero_serie = ?")) {
            s.setString(1, serie("G"));
            s.executeUpdate();
        }

        assertEquals(2, servicio.listar(idProducto, null).size());
        assertEquals(serie("G"), servicio.listar(idProducto, EstadoMercancia.VENDIDO).get(0).numeroSerie());
        assertEquals(1, servicio.listar(idProducto, EstadoMercancia.EN_ALMACEN).size());
    }

    private void insertarSinQr(String numeroSerie) throws SQLException {
        try (Connection c = base.conexiones.abrir();
             PreparedStatement s = c.prepareStatement(
                     "INSERT INTO mercancia (numero_serie, id_producto, estado) VALUES (?, ?, 'EN_ALMACEN')")) {
            s.setString(1, numeroSerie);
            s.setInt(2, idProducto);
            s.executeUpdate();
        }
    }
}
