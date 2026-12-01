package mx.uady.inventario.central.repository;

import java.sql.Connection;
import java.sql.SQLException;

import mx.uady.inventario.central.util.ConexionBD;
import mx.uady.inventario.central.util.ConfiguracionBD;

/** Abre conexiones JDBC; permite sustituir la base de datos en pruebas. */
@FunctionalInterface
public interface ProveedorConexion {

    /**
     * Abre una conexión nueva.
     *
     * @return una conexión abierta que el llamador debe cerrar
     * @throws SQLException si no se puede conectar
     */
    Connection abrir() throws SQLException;

    /**
     * Conexiones a MariaDB con la configuración indicada.
     *
     * @param configuracion host, puerto, base de datos y credenciales leídos del entorno
     * @return proveedor que abre una conexión nueva en cada llamada
     */
    static ProveedorConexion de(ConfiguracionBD configuracion) {
        return () -> ConexionBD.abrir(configuracion);
    }
}
