package mx.uady.inventario.central.service;

/** Un dato capturado no cumple las reglas de negocio (nombre vacío, precio no positivo, etc.). */
public class ValidacionException extends NegocioException {

    /**
     * Crea la excepción con el mensaje de la regla incumplida.
     *
     * @param mensajeParaUsuario mensaje en español que indica el valor esperado
     */
    public ValidacionException(String mensajeParaUsuario) {
        super(mensajeParaUsuario);
    }
}
