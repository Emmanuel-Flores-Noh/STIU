package mx.uady.inventario.common.error;

/**
 * Catalogo de errores del contrato de comunicacion.
 */
public enum CodigoError {
    /**     Error: Un servicio desconocido, por lo que desata error     */
    SERVICIO_DESCONOCIDO("E001", "Servicio desconocido"),
    /**     Error: Cuando una operación no existe en el servicio     */
    OPERACION_NO_SOPORTADA("E002", "Operacion no soportada"),
    /**     Error: Los parametros de la operación son invalidos o faltantes    */
    PARAMETROS_INVALIDOS("E003", "Parametros invalidos"),
    /**     Error: Un proveedor que no esta registrado intenta acceder     */
    PROVEEDOR_NO_REGISTRADO("E004", "Proveedor no registrado"),
    /**     Error: El tiempo de respuesta del servicio ha sido superado     */
    TIMEOUT("E005", "Tiempo de espera agotado"),
    /**     Error: El recurso solicitado no existe     */
    RECURSO_NO_ENCONTRADO("E006", "Recurso no encontrado"),
    /**     Error: Ha ocurrido un error en el servidor     */
    ERROR_INTERNO("E999", "Error interno del sistema");

    private final String codigo;
    private final String mensajePorDefecto;

    /**
     * Contructor para crear un tipo de error
     * @param codigo codigo de error
     * @param mensajePorDefecto mensaje por defecto para el código de error
     */
    CodigoError(String codigo, String mensajePorDefecto) {
        this.codigo = codigo;
        this.mensajePorDefecto = mensajePorDefecto;
    }

    /**
     * Regresa el código de error
     * @return Código de rror
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Obtiene el mensaje de error por defecto
     * @return mensaje de error por defecto
     */
    public String getMensajePorDefecto() {
        return mensajePorDefecto;
    }
}
