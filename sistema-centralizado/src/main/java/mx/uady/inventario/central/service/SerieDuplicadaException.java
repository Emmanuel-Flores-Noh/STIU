package mx.uady.inventario.central.service;

/** Ya existe una unidad registrada con el mismo número de serie. */
public class SerieDuplicadaException extends NegocioException {

    /** Serie de la unidad que se intentó registrar. */
    private final String numeroSerie;

    /**
     * Crea la excepción para la serie repetida.
     *
     * @param numeroSerie serie que ya está registrada
     */
    public SerieDuplicadaException(String numeroSerie) {
        this(numeroSerie, null);
    }

    /**
     * Crea la excepción para la serie repetida con la causa original.
     *
     * @param numeroSerie serie que ya está registrada
     * @param causa       error de la base de datos por clave duplicada, o {@code null}
     */
    public SerieDuplicadaException(String numeroSerie, Throwable causa) {
        super("Ya existe una unidad con el número de serie \"" + numeroSerie + "\".", causa);
        this.numeroSerie = numeroSerie;
    }

    /**
     * Devuelve la serie rechazada, tal como se capturó.
     *
     * @return número de serie duplicado
     */
    public String getNumeroSerie() {
        return numeroSerie;
    }
}
