package mx.uady.inventario.central.service;

/**
 * Fallo técnico al acceder a la base de datos o al almacenamiento (conexión caída, error SQL, disco).
 * La causa original se conserva para el registro; la interfaz muestra un mensaje genérico.
 */
public class AccesoDatosException extends RuntimeException {

    /**
     * Crea la excepción con el detalle técnico del fallo.
     *
     * @param detalle descripción de la operación que falló, para el registro
     * @param causa   excepción original (por ejemplo, la {@code SQLException})
     */
    public AccesoDatosException(String detalle, Throwable causa) {
        super(detalle, causa);
    }
}
