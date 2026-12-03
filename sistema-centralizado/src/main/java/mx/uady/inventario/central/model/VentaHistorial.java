package mx.uady.inventario.central.model;

import java.time.LocalDateTime;

/**
 * Datos presentados por la pantalla de historial de ventas.
 *
 * @param idVenta     identificador de la venta
 * @param numeroSerie serie de la unidad vendida
 * @param producto    nombre del producto
 * @param tienda      nombre de la tienda donde se vendió
 * @param usuario     nombre completo del encargado que registró la venta
 * @param fechaVenta  fecha y hora de la venta, en la zona horaria del servidor
 * @param idProducto  identificador del producto, para abrir el QR de la unidad
 */
public record VentaHistorial(int idVenta, String numeroSerie, String producto,
        String tienda, String usuario, LocalDateTime fechaVenta, int idProducto) {
}
