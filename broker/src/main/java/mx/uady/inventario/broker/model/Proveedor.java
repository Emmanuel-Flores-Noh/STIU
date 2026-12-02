package mx.uady.inventario.broker.model;

/**
 * Endpoint de un proveedor registrado en el broker.
 *
 * @param servicio nombre logico del servicio que atiende el proveedor
 * @param host     direccion IP o nombre de host del proveedor
 * @param puerto   puerto TCP del proveedor (rango valido: 1 a 65535)
 */
public record Proveedor(String servicio, String host, int puerto) {

    /**
     * Valida que el servicio y el host no esten vacios y que el puerto este dentro del rango TCP valido.
     *
     * @throws IllegalArgumentException si servicio o host son nulos/vacios, o si el puerto esta fuera de 1..65535
     */
    public Proveedor {
        if (servicio == null || servicio.isBlank()) {
            throw new IllegalArgumentException("servicio es obligatorio");
        }
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("host es obligatorio");
        }
        if (puerto < 1 || puerto > 65535) {
            throw new IllegalArgumentException("puerto fuera de rango");
        }
    }
}
