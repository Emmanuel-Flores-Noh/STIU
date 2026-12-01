package mx.uady.inventario.central.service;

/**
 * Indica que no fue posible generar o almacenar un código QR.
 */
public class QrGenerationException extends Exception {

    /**
     * Crea la excepción para un dato inválido; no lleva causa.
     *
     * @param message descripción del dato rechazado
     */
    public QrGenerationException(String message) {
        super(message);
    }

    /**
     * Crea la excepción para un fallo de codificación o de escritura del PNG.
     *
     * @param message descripción del fallo
     * @param cause   excepción original de E/S o de ZXing
     */
    public QrGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
