package mx.uady.inventario.central.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba de integracion contra una MariaDB real.
 *
 * <p>Se activa solo cuando {@code DB_PASSWORD} esta definida, para que la suite
 * normal (`mvn test`) siga funcionando sin base de datos. Con MariaDB levantada
 * se ejecuta con las mismas variables {@code DB_*} que usa el Sistema 1.</p>
 */
@Tag("mariadb")
@EnabledIfEnvironmentVariable(named = "DB_PASSWORD", matches = ".+",
        disabledReason = "Requiere MariaDB real y las variables DB_* definidas")
class ConexionBDIntegracionTest {

    @Test
    @Tag("RNF-14")
    @Tag("RNF-34")
    @DisplayName("RNF-14, RNF-34 · Conecta y encuentra la semilla")
    void conectaYEncuentraLaSemilla() throws SQLException {
        ConfiguracionBD configuracion = ConfiguracionBD.desdeEntorno();

        try (Connection conexion = ConexionBD.abrir(configuracion);
             Statement sentencia = conexion.createStatement()) {

            try (ResultSet resultado = sentencia.executeQuery("SELECT 1")) {
                assertTrue(resultado.next(), "La consulta SELECT 1 no devolvio filas");
                assertEquals(1, resultado.getInt(1));
            }

            assertEquals(3, contar(sentencia, "roles"));
            assertEquals(4, contar(sentencia, "usuarios"));
            assertEquals(3, contar(sentencia, "tiendas_almacenes"));
            assertEquals(5, contar(sentencia, "productos"));
            assertEquals(10, contar(sentencia, "mercancia"));
        }
    }

    @Test
    @Tag("RNF-14")
    @DisplayName("RNF-14 · La base de datos tiene exactamente las siete tablas del esquema definido")
    void laBaseDeDatosTieneLasSieteTablasDelEsquema() throws SQLException {
        Set<String> esperadas = Set.of("roles", "usuarios", "productos", "historial_precio",
                "mercancia", "tiendas_almacenes", "ventas");
        Set<String> encontradas = new TreeSet<>();

        try (Connection conexion = ConexionBD.abrir(ConfiguracionBD.desdeEntorno());
             Statement sentencia = conexion.createStatement();
             ResultSet tablas = sentencia.executeQuery(
                     "SELECT table_name FROM information_schema.tables WHERE table_schema = DATABASE()")) {
            while (tablas.next()) {
                encontradas.add(tablas.getString(1).toLowerCase());
            }
        }

        assertEquals(new TreeSet<>(esperadas), encontradas);
    }

    private static int contar(Statement sentencia, String tabla) throws SQLException {
        // El nombre de la tabla viene de constantes de la prueba, no de entrada externa.
        try (ResultSet resultado = sentencia.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
            assertTrue(resultado.next(), "La tabla " + tabla + " no devolvio conteo");
            return resultado.getInt(1);
        }
    }
}
