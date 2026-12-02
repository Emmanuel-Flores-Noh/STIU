package mx.uady.inventario.common.contrato;

/**
 * Estado de ejecucion de una respuesta del contrato.
 * Se decidio por un enum simple en lugar de diversas clases para disminuir la cantidad de clases
 */
public enum EstadoRespuesta {
    /** Estado de la respuesta es éxito      */
    EXITO,
    /** Estado de la respuesta con error */
    ERROR
}
