package mx.uady.inventario.central.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import mx.uady.inventario.central.view.comun.ResumenTabla;
import mx.uady.inventario.central.view.comun.TablaFiltrable;
import mx.uady.inventario.central.view.components.QrVista;
import mx.uady.inventario.common.modelo.EstadoMercancia;
import mx.uady.inventario.common.modelo.Mercancia;
import mx.uady.inventario.common.modelo.Producto;

/**
 * Pantalla de mercancía: registro de unidades físicas y tabla filtrable por producto y estado.
 * Reúne el formulario de registro ({@link RegistroMercanciaForm}), la barra de filtros
 * ({@link FiltrosMercanciaBar}) y la tabla de unidades. No contiene lógica de negocio;
 * {@code MercanciaController} reacciona a sus eventos.
 *
 * @serial exclude Componente de Swing que no se serializa.
 */
public class MercanciaPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    static final String TODOS = FiltrosMercanciaBar.TODOS;
    static final String SIN_PRODUCTOS = RegistroMercanciaForm.SIN_PRODUCTOS;
    private static final String SIN_RESULTADOS_FILTRADOS = "No hay unidades con los filtros elegidos.";
    private static final ResumenTabla RESUMEN = new ResumenTabla("No hay unidades registradas.",
            "Ninguna unidad coincide con «%s».", "%d de %d unidades", "1 unidad", "%d unidades");

    private final RegistroMercanciaForm registro = new RegistroMercanciaForm();
    private final FiltrosMercanciaBar filtros = new FiltrosMercanciaBar();
    private final MercanciaTableModel modelo = new MercanciaTableModel();
    private final TablaFiltrable<MercanciaTableModel, Mercancia> tablaFiltrable =
            new TablaFiltrable<MercanciaTableModel, Mercancia>(modelo, modelo::getFila)
                    .ordenarPor(MercanciaTableModel.COL_SERIE);
    private final JTable tabla = tablaFiltrable.tabla();
    private final JLabel estado = new JLabel(" ");

    private Runnable alVerQr = () -> { };
    private boolean cargado;

    /** Crea la pantalla con el formulario de registro, la barra de filtros y la tabla de unidades. */
    public MercanciaPanel() {
        super(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        tabla.setName("tablaUnidades");
        estado.setName("estadoUnidades");

        filtros.alBuscar(this::aplicarBusqueda);
        filtros.alVerQr(() -> alVerQr.run());

        add(registro, BorderLayout.NORTH);
        JPanel consulta = new JPanel(new BorderLayout(0, 8));
        consulta.add(filtros, BorderLayout.NORTH);
        consulta.add(new JScrollPane(construirTabla()), BorderLayout.CENTER);
        estado.putClientProperty("FlatLaf.styleClass", "small");
        consulta.add(estado, BorderLayout.SOUTH);
        add(consulta, BorderLayout.CENTER);
    }

    private JTable construirTabla() {
        tabla.getColumnModel().getColumn(MercanciaTableModel.COL_SERIE).setPreferredWidth(180);
        tabla.getColumnModel().getColumn(MercanciaTableModel.COL_PRODUCTO).setPreferredWidth(320);
        tabla.getColumnModel().getColumn(MercanciaTableModel.COL_ESTADO).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(MercanciaTableModel.COL_QR).setPreferredWidth(90);

        tablaFiltrable.alSeleccionar(() -> filtros.setVerQrHabilitado(seleccionada().isPresent()));
        tablaFiltrable.alDobleClic(() -> {
            if (filtros.verQrHabilitado()) {
                alVerQr.run();
            }
        });
        return tabla;
    }

    private void aplicarBusqueda() {
        tablaFiltrable.filtrarPorTexto(MercanciaTableModel.COL_SERIE, filtros.textoBusqueda());
        actualizarResumen();
    }

    private void actualizarResumen() {
        if (!cargado) {
            return;
        }
        int total = tablaFiltrable.totalFilas();
        int visibles = tablaFiltrable.filasVisibles();
        estado.setText(total == 0 && filtros.hayFiltros()
                ? SIN_RESULTADOS_FILTRADOS
                : RESUMEN.texto(total, visibles, filtros.textoBusqueda()));
    }

    // ---- API para el controlador ----

    /**
     * Acción del botón Registrar y de Enter en el campo de serie.
     *
     * @param accion acción que registra la unidad capturada
     */
    public void alRegistrar(Runnable accion) {
        registro.alRegistrar(accion);
    }

    /**
     * Acción al cambiar el filtro de producto o de estado.
     *
     * @param accion acción que recarga las unidades con los filtros elegidos
     */
    public void alCambiarFiltros(Runnable accion) {
        filtros.alCambiarFiltros(accion);
    }

    /**
     * Acción del botón Ver QR y del doble clic en una unidad.
     *
     * @param accion acción que muestra el QR de la unidad seleccionada
     */
    public void alVerQr(Runnable accion) {
        this.alVerQr = accion;
    }

    /**
     * Rellena ambos combos conservando la selección actual cuando el producto sigue existiendo.
     *
     * @param productos productos del catálogo
     */
    public void mostrarProductos(List<Producto> productos) {
        registro.mostrarProductos(productos);
        filtros.mostrarProductos(productos);
        cargado = true;
    }

    /**
     * Muestra las unidades en la tabla y actualiza el resumen.
     *
     * @param unidades  unidades que cumplen los filtros de producto y estado
     * @param productos productos del catálogo, para mostrar el nombre de cada unidad
     */
    public void mostrarUnidades(List<Mercancia> unidades, List<Producto> productos) {
        Map<Integer, String> nombres = productos.stream()
                .collect(Collectors.toMap(Producto::idProducto, Producto::nombre, (a, b) -> a));
        cargado = true;
        modelo.setFilas(unidades, nombres);
        actualizarResumen();
    }

    /**
     * Sustituye la fila de una unidad (p. ej. cuando se generó su QR).
     *
     * @param unidad datos nuevos de la unidad
     */
    public void actualizarUnidad(Mercancia unidad) {
        modelo.actualizar(unidad);
    }

    /**
     * Selecciona la unidad en la tabla.
     *
     * @param numeroSerie serie de la unidad, sin distinguir mayúsculas
     * @return {@code true} si la unidad está visible con los filtros actuales y quedó seleccionada
     */
    public boolean seleccionarUnidad(String numeroSerie) {
        return tablaFiltrable.seleccionarFilaDelModelo(modelo.indiceDe(numeroSerie));
    }

    /**
     * Unidad seleccionada en la tabla.
     *
     * @return la unidad, o vacío si no hay selección
     */
    public Optional<Mercancia> seleccionada() {
        return tablaFiltrable.seleccionada();
    }

    /**
     * Nombre de un producto según los datos cargados en la tabla.
     *
     * @param idProducto identificador del producto
     * @return su nombre, o «Producto #id» si no se conoce
     */
    public String nombreProducto(int idProducto) {
        return modelo.nombreProducto(idProducto);
    }

    /**
     * Producto elegido en el formulario de registro.
     *
     * @return el producto, o vacío si no hay productos
     */
    public Optional<Producto> productoParaRegistrar() {
        return registro.productoElegido();
    }

    /**
     * Número de serie escrito en el formulario, tal como se capturó.
     *
     * @return texto del campo de serie
     */
    public String serieCapturada() {
        return registro.serieCapturada();
    }

    /** Vacía el campo de serie para capturar la siguiente unidad. */
    public void limpiarSerie() {
        registro.limpiarSerie();
    }

    /**
     * Muestra (o borra, con {@code null}) el error del número de serie y resalta el campo.
     *
     * @param error mensaje en español, o {@code null} para borrarlo
     */
    public void mostrarErrorSerie(String error) {
        registro.mostrarError(error);
    }

    /**
     * Producto elegido en el filtro, o {@code null} para todos.
     *
     * @return identificador del producto, o {@code null}
     */
    public Integer filtroProductoSeleccionado() {
        return filtros.productoSeleccionado();
    }

    /**
     * Estado elegido en el filtro, o {@code null} para todos.
     *
     * @return estado elegido, o {@code null}
     */
    public EstadoMercancia filtroEstadoSeleccionado() {
        return filtros.estadoSeleccionado();
    }

    /**
     * Abre la vista previa del código QR de la unidad, con el nombre de su producto.
     *
     * @param unidad unidad con su PNG ya generado
     */
    public void mostrarQr(Mercancia unidad) {
        QrVista.mostrar(this, unidad, nombreProducto(unidad.idProducto()));
    }

    /**
     * Muestra un texto en la línea de estado de la pantalla.
     *
     * @param texto mensaje para el administrador
     */
    public void setEstado(String texto) {
        estado.setText(texto);
    }

    /**
     * Controles que se bloquean mientras hay una operación en curso.
     *
     * @return controles del formulario de registro y de la barra de filtros
     */
    public Component[] controles() {
        return Stream.concat(Arrays.stream(registro.controles()), Arrays.stream(filtros.controles()))
                .toArray(Component[]::new);
    }
}
