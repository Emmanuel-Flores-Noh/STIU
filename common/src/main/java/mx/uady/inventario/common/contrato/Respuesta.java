package mx.uady.inventario.common.contrato;

import com.google.gson.JsonElement;
import mx.uady.inventario.common.error.CodigoError;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Contrato de respuesta intercambiado entre proveedor, broker y cliente.
 * Los atributos son finales y privados debido a que cuando se construye una respuesta esta debe de ser inmutable
 * no debe de cambiar debido a que el sistema 1 debe de crear y enviar una respuesta cuando rechace / realice la operacion y posterior envie la respuesa al
 * broker para que el sistema 2 pueda recibirla
 */
public class Respuesta {
    final private String idSolicitud;
    final private JsonElement resultado;
    final private EstadoRespuesta estado;
    final private CodigoError codigoError;
    final private String mensajeError;
    final private LocalDateTime fechaHora;

    /**
     * Constructor privado de respuesta.
     * Se encapsula para forzar la creación de instancias mediante los métodos de fábrica
     *
     * @param idSolicitud  identificador de la solicitud asociada a esta respuesta
     * @param resultado    contenido JSON resultante de la operación exitosa, o {@code null} si hubo error
     * @param estado       estado final de la respuesta
     * @param codigoError  código de error en caso de fallo, o {@code null} si la operación fue exitosa
     * @param mensajeError mensaje descriptivo del error, o {@code null} si no aplica
     * @param fechaHora    marca de tiempo en la que se generó la respuesta
     */
    private Respuesta(String idSolicitud, JsonElement resultado, EstadoRespuesta estado, CodigoError codigoError, String mensajeError, LocalDateTime fechaHora) {
        this.idSolicitud = idSolicitud;
        this.resultado = resultado;
        this.estado = estado;
        this.codigoError = codigoError;
        this.mensajeError = mensajeError;
        this.fechaHora = fechaHora;
    }

    /**
     * Genera una respuesta exitosa
     * @param idSolicitud El id de la solicitud que recibira la respuesta
     * @param resultado El resultado de la operacion
     * @return La respuesta exitosa generada
     */
    public static Respuesta exito(String idSolicitud, JsonElement resultado) {
        return new Respuesta(idSolicitud, resultado, EstadoRespuesta.EXITO, null, null, LocalDateTime.now());
    }

    /**
     * Comprueba si un mensaje de error es valido
     * @param mensajeError El mensaje a evaluar
     * @return {@code true} Si el mensaje es valido
     */
    private static boolean mensajeErrorValido(String mensajeError) {
        return mensajeError != null && ! mensajeError.isBlank();
    }

    /**
     * Comprueba si un codigo de error es valido
     * @param codigoError el codigo de error a evaluar
     * @return {@code true} Si el codigo de error es valido
     */
    private static boolean codigoErrorValido(CodigoError codigoError) {
        return codigoError != null;
    }

    /**
     * Metodo para generar una respuesta de error para enviar al cliente
     * @param idSolicitud El id de la solicitud a quien se le enviara la respuesta
     * @param codigoError El codigo de error
     * @param mensajeError El mensaje de error
     * @return la respuesta de error generada
     */
    public static Respuesta error(String idSolicitud, CodigoError codigoError, String mensajeError) {
        String mensaje;

        /* Aplicamos Descompose conditional */
        if( mensajeErrorValido( mensajeError ) ) {
            mensaje = mensajeError;
        }
        else {
            mensaje = codigoErrorValido(codigoError) ? codigoError.getMensajePorDefecto() : null;
        }

        return new Respuesta(idSolicitud, null, EstadoRespuesta.ERROR, codigoError, mensaje, LocalDateTime.now());
    }

    /**
     * Obtiene el identificador de la solicitud asociada a la respuesta.
     *
     * @return el ID de la solicitud
     */
    public String getIdSolicitud() {
        return idSolicitud;
    }

    /**
     * Obtiene el resultado de la operación en formato JSON.
     *
     * @return el elemento JSON del resultado, o {@code null} si la respuesta es de error
     */
    public JsonElement getResultado() {
        return resultado;
    }

    /**
     * Obtiene el estado de la respuesta
     * @return estado de respuesta
     */
    public EstadoRespuesta getEstado() {
        return estado;
    }

    /**
     * Obtiene el código de error de la respuesta.
     *
     * @return el código de error, o {@code null} si no hubo error
     */
    public CodigoError getCodigoError() {
        return codigoError;
    }

    /**
     * Obtiene el mensaje de error de la respuesta.
     *
     * @return el mensaje de error, o {@code null} si no aplica
     */
    public String getMensajeError() {
        return mensajeError;
    }

    /**
     * Obtiene la fecha y hora en que se creó la respuesta.
     *
     * @return la fecha y hora de generación
     */
    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Respuesta otraRespuesta)) {
            return false;
        }
        return Objects.equals(idSolicitud, otraRespuesta.idSolicitud)
                && Objects.equals(resultado, otraRespuesta.resultado)
                && estado == otraRespuesta.estado
                && codigoError == otraRespuesta.codigoError
                && Objects.equals(mensajeError, otraRespuesta.mensajeError)
                && Objects.equals(fechaHora, otraRespuesta.fechaHora);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSolicitud, resultado, estado, codigoError, mensajeError, fechaHora);
    }

    @Override
    public String toString() {
        return "Respuesta {" +
                "idSolicitud='" + idSolicitud + '\'' +
                ", resultado=" + resultado +
                ", estado=" + estado +
                ", codigoError=" + codigoError +
                ", mensajeError='" + mensajeError + '\'' +
                ", fechaHora=" + fechaHora +
                '}';
    }
}