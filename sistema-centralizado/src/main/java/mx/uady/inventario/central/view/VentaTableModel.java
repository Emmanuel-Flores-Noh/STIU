package mx.uady.inventario.central.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.table.AbstractTableModel;

import mx.uady.inventario.common.modelo.EstadoMercancia;
import mx.uady.inventario.common.modelo.Mercancia;

/**
 * Modelo de la tabla de mercancías disponibles para venta.
 *
 * @serial exclude Modelo de una tabla de Swing que no se serializa.
 */
public final class VentaTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    /** Columna «Número de serie». */
    public static final int COL_SERIE = 0;
    /** Columna «Producto». */
    public static final int COL_PRODUCTO = 1;
    /** Columna «Estado». */
    public static final int COL_ESTADO = 2;

    private static final String[] COLUMNAS = {"Número de serie", "Producto", "Estado"};

    private final List<Mercancia> filas = new ArrayList<>();
    private final Map<Integer, String> nombresProducto = new HashMap<>();

    /** Crea el modelo sin filas. */
    public VentaTableModel() {
    }

    /**
     * Sustituye todas las filas.
     *
     * @param mercancias unidades disponibles para vender
     * @param nombres    nombre de cada producto por su identificador
     */
    public void setFilas(List<Mercancia> mercancias, Map<Integer, String> nombres) {
        filas.clear();
        filas.addAll(mercancias);
        nombresProducto.clear();
        nombresProducto.putAll(nombres);
        fireTableDataChanged();
    }

    /**
     * Devuelve la unidad de una fila del modelo.
     *
     * @param fila índice en el modelo (no en la vista ordenada)
     * @return unidad de esa fila
     */
    public Mercancia getFila(int fila) {
        return filas.get(fila);
    }

    /**
     * Índice en el modelo de la unidad con ese número de serie (sin distinguir mayúsculas), o -1.
     *
     * @param numeroSerie serie a buscar
     * @return índice en el modelo, o -1 si no está
     */
    public int indiceDe(String numeroSerie) {
        for (int i = 0; i < filas.size(); i++) {
            if (filas.get(i).numeroSerie().equalsIgnoreCase(numeroSerie)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Nombre del producto para mostrar en la tabla.
     *
     * @param idProducto identificador del producto
     * @return su nombre, o «Producto #id» si no se conoce
     */
    public String nombreProducto(int idProducto) {
        return nombresProducto.getOrDefault(idProducto, "Producto #" + idProducto);
    }

    /**
     * Texto legible del estado; el mismo que usa la tabla de Mercancía.
     *
     * @param estado estado de la unidad
     * @return «En almacén» o «Vendido»
     */
    public static String textoEstado(EstadoMercancia estado) {
        return MercanciaTableModel.texto(estado);
    }

    @Override
    public int getRowCount() {
        return filas.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Mercancia mercancia = filas.get(fila);
        return switch (columna) {
            case COL_SERIE -> mercancia.numeroSerie();
            case COL_PRODUCTO -> nombreProducto(mercancia.idProducto());
            case COL_ESTADO -> textoEstado(mercancia.estado());
            default -> throw new IndexOutOfBoundsException("Columna inexistente: " + columna);
        };
    }
}
