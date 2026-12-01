package mx.uady.inventario.central.service;

/**
 * Error esperado de una regla de negocio (dato inválido, número de serie duplicado, etc.).
 * Su mensaje está redactado para mostrarse tal cual al usuario.
 */
public class NegocioException extends RuntimeException {

    /**
     * Crea la excepción con un mensaje listo para mostrarse.
     *
     * @param mensajeParaUsuario mensaje en español que se muestra tal cual al usuario
     */
    public NegocioException(String mensajeParaUsuario) {
        super(mensajeParaUsuario);
    }

    /**
     * Crea la excepción con un mensaje listo para mostrarse y la causa original.
     *
     * @param mensajeParaUsuario mensaje en español que se muestra tal cual al usuario
     * @param causa              excepción que originó el rechazo
     */
    public NegocioException(String mensajeParaUsuario, Throwable causa) {
        super(mensajeParaUsuario, causa);
    }
}
