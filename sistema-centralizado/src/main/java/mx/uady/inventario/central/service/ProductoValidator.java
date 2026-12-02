package mx.uady.inventario.central.service;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

import mx.uady.inventario.common.modelo.Producto;

/**
 * Reglas de captura de un producto, alineadas con la tabla {@code productos}.
 * La interfaz usa {@link #errores} para marcar cada campo; los servicios usan {@link #exigirValido}.
 */
public final class ProductoValidator {

    /** Campos validables del formulario de producto. */
    public enum Campo {
        /** Nombre del producto. */
        NOMBRE,
        /** Descripción opcional. */
        DESCRIPCION,
        /** Precio actual en MXN. */
        PRECIO
    }

    static final int LONGITUD_MAXIMA_NOMBRE = 150;
    static final BigDecimal PRECIO_MAXIMO = new BigDecimal("99999999.99");

    private ProductoValidator() {
    }

    /**
     * Devuelve los errores por campo; el mapa vacío significa que los datos son válidos.
     *
     * @param nombre nombre capturado; no cuentan los espacios al inicio y al final
     * @param precio precio capturado, o {@code null} si no se pudo interpretar
     * @return mensaje en español de cada campo inválido
     */
    public static Map<Campo, String> errores(String nombre, BigDecimal precio) {
        Map<Campo, String> errores = new EnumMap<>(Campo.class);

        if (nombre == null || nombre.isBlank()) {
            errores.put(Campo.NOMBRE, "El nombre es obligatorio.");
        } else if (nombre.strip().length() > LONGITUD_MAXIMA_NOMBRE) {
            errores.put(Campo.NOMBRE, "El nombre admite como máximo " + LONGITUD_MAXIMA_NOMBRE + " caracteres.");
        }

        if (precio == null) {
            errores.put(Campo.PRECIO, "El precio es obligatorio.");
        } else if (precio.signum() <= 0) {
            errores.put(Campo.PRECIO, "El precio debe ser mayor que 0.");
        } else if (precio.stripTrailingZeros().scale() > 2) {
            errores.put(Campo.PRECIO, "El precio admite como máximo 2 decimales.");
        } else if (precio.compareTo(PRECIO_MAXIMO) > 0) {
            errores.put(Campo.PRECIO, "El precio no puede ser mayor que " + PRECIO_MAXIMO.toPlainString() + ".");
        }

        return errores;
    }

    /**
     * Valida el producto y lo devuelve listo para guardar: nombre sin espacios sobrantes
     * y descripción vacía como {@code null}.
     *
     * @param producto datos capturados
     * @return copia normalizada del producto
     * @throws ValidacionException si algún dato es inválido
     */
    public static Producto normalizar(Producto producto) {
        exigirValido(producto);
        String descripcion = producto.descripcion();
        return new Producto(producto.idProducto(), producto.nombre().strip(),
                descripcion == null || descripcion.isBlank() ? null : descripcion.strip(),
                producto.precioActual());
    }

    /**
     * Lanza {@link ValidacionException} con el primer error encontrado.
     *
     * @param producto datos a validar
     * @throws ValidacionException si el producto es nulo o algún dato es inválido
     */
    public static void exigirValido(Producto producto) {
        if (producto == null) {
            throw new ValidacionException("No se indicó el producto.");
        }
        Map<Campo, String> errores = errores(producto.nombre(), producto.precioActual());
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores.values().iterator().next());
        }
    }
}
