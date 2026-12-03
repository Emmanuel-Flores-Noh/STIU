package mx.uady.inventario.central.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeSet;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentListener;

import mx.uady.inventario.central.model.VentaHistorial;
import mx.uady.inventario.central.view.comun.Combos;
import mx.uady.inventario.central.view.comun.Documentos;
import mx.uady.inventario.central.view.comun.ResumenTabla;
import mx.uady.inventario.central.view.comun.TablaFiltrable;

/**
 * Historial de ventas con filtros por tienda, producto, rango de fechas y número de serie.
 *
 * @serial exclude Componente de Swing que no se serializa.
 */
public final class VentaHistorialPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    static final String TODAS = "Todas";
    static final String TODOS = "Todos";
    private static final String FECHA_INVALIDA =
            "Las fechas deben escribirse como aaaa-mm-dd, por ejemplo 2026-11-12.";
    private static final ResumenTabla RESUMEN = new ResumenTabla("Todavía no hay ventas registradas.",
            "Ninguna venta coincide con los filtros.", "%d de %d ventas", "1 venta", "%d ventas");

    private final VentaHistorialTableModel modelo = new VentaHistorialTableModel();
    private final TablaFiltrable<VentaHistorialTableModel, VentaHistorial> tablaFiltrable =
            new TablaFiltrable<>(modelo, modelo::getFila);
    private final JTable tabla = tablaFiltrable.tabla();
    private final JTextField serie = new JTextField(12);
    private final JComboBox<String> tienda = new JComboBox<>();
    private final JComboBox<String> producto = new JComboBox<>();
    private final JTextField desde = new JTextField(9);
    private final JTextField hasta = new JTextField(9);
    private final JButton actualizar = new JButton("Actualizar");
    private final JButton abrirQr = new JButton("Abrir QR");
    private final JLabel estado = new JLabel(" ");
    private Runnable alActualizar = () -> { };
    private Runnable alAbrirQr = () -> { };
    private boolean ajustandoCombos;

    /** Crea la pestaña con los filtros, la tabla de ventas y el botón Abrir QR. */
    public VentaHistorialPanel() {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        construirControles();
        tabla.setName("tablaHistorialVentas");
        estado.setName("estadoHistorialVentas");
        tablaFiltrable.alSeleccionar(() -> abrirQr.setEnabled(seleccionada().isPresent()));
        tablaFiltrable.alDobleClic(() -> {
            if (abrirQr.isEnabled()) {
                alAbrirQr.run();
            }
        });
        abrirQr.setName("abrirQrVenta");
        abrirQr.setEnabled(false);
        abrirQr.addActionListener(e -> alAbrirQr.run());
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        estado.putClientProperty("FlatLaf.styleClass", "small");
        add(estado, BorderLayout.SOUTH);
    }

    private void construirControles() {
        serie.setName("busquedaSerieHistorial");
        tienda.setName("filtroTiendaVentas");
        producto.setName("filtroProductoVentas");
        desde.setName("filtroDesdeVentas");
        hasta.setName("filtroHastaVentas");
        actualizar.setName("actualizarHistorialVentas");

        serie.putClientProperty("JTextField.placeholderText", "Número de serie");
        serie.putClientProperty("JTextField.showClearButton", true);
        desde.putClientProperty("JTextField.placeholderText", "aaaa-mm-dd");
        hasta.putClientProperty("JTextField.placeholderText", "aaaa-mm-dd");
        tienda.addItem(TODAS);
        producto.addItem(TODOS);

        DocumentListener cambios = Documentos.alCambiar(this::aplicarFiltros);
        serie.getDocument().addDocumentListener(cambios);
        desde.getDocument().addDocumentListener(cambios);
        hasta.getDocument().addDocumentListener(cambios);
        tienda.addActionListener(e -> {
            if (!ajustandoCombos) {
                aplicarFiltros();
            }
        });
        producto.addActionListener(e -> {
            if (!ajustandoCombos) {
                aplicarFiltros();
            }
        });
        actualizar.addActionListener(e -> alActualizar.run());

        // Dos filas para que todos los filtros quepan aunque la ventana no esté maximizada.
        JPanel catalogos = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        catalogos.add(serie);
        catalogos.add(new JLabel("Tienda"));
        catalogos.add(tienda);
        catalogos.add(new JLabel("Producto"));
        catalogos.add(producto);

        JPanel fechas = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        fechas.add(new JLabel("Desde"));
        fechas.add(desde);
        fechas.add(new JLabel("Hasta"));
        fechas.add(hasta);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acciones.add(actualizar);
        acciones.add(abrirQr);

        JPanel segundaFila = new JPanel(new BorderLayout());
        segundaFila.add(fechas, BorderLayout.WEST);
        segundaFila.add(acciones, BorderLayout.EAST);

        JPanel barra = new JPanel(new GridLayout(2, 1, 0, 6));
        barra.add(catalogos);
        barra.add(segundaFila);
        add(barra, BorderLayout.NORTH);
    }

    private void aplicarFiltros() {
        CriteriosHistorialVentas criterios = CriteriosHistorialVentas.de(serie.getText(), elegido(tienda),
                elegido(producto), desde.getText(), hasta.getText());
        tablaFiltrable.filtrar(criterios::cumple);
        actualizarResumen(criterios.fechaInvalida());
    }

    private void actualizarResumen(boolean fechaInvalida) {
        estado.setText(fechaInvalida
                ? FECHA_INVALIDA
                : RESUMEN.texto(tablaFiltrable.totalFilas(), tablaFiltrable.filasVisibles(), null));
    }

    /** Valor elegido en un combo de filtro, o {@code null} si es "Todas"/"Todos". */
    private static String elegido(JComboBox<String> combo) {
        return combo.getSelectedIndex() > 0 ? (String) combo.getSelectedItem() : null;
    }

    /** Rellena un combo con los valores distintos del historial, conservando la opción elegida. */
    private void rellenar(JComboBox<String> combo, String opcionTodos, List<VentaHistorial> ventas,
            Function<VentaHistorial, String> valor) {
        List<String> opciones = new ArrayList<>();
        opciones.add(opcionTodos);
        opciones.addAll(new TreeSet<>(ventas.stream().map(valor).filter(Objects::nonNull).toList()));
        Combos.rellenarConservando(combo, opciones, Function.identity());
    }

    // ---- API para el controlador ----

    /**
     * Muestra las ventas, rellena los combos de tienda y producto y aplica los filtros actuales.
     *
     * @param ventas ventas de la más reciente a la más antigua
     */
    public void mostrarVentas(List<VentaHistorial> ventas) {
        ajustandoCombos = true;
        try {
            rellenar(tienda, TODAS, ventas, VentaHistorial::tienda);
            rellenar(producto, TODOS, ventas, VentaHistorial::producto);
        } finally {
            ajustandoCombos = false;
        }
        modelo.setFilas(ventas);
        aplicarFiltros();
    }

    /**
     * Venta seleccionada en la tabla.
     *
     * @return la venta, o vacío si no hay selección
     */
    public Optional<VentaHistorial> seleccionada() {
        return tablaFiltrable.seleccionada();
    }

    /**
     * Muestra un texto en la línea de estado de la pestaña.
     *
     * @param texto mensaje para el administrador
     */
    public void setEstado(String texto) {
        estado.setText(texto);
    }

    /**
     * Acción del botón Actualizar.
     *
     * @param accion acción que recarga el historial
     */
    public void alActualizar(Runnable accion) {
        alActualizar = accion;
    }

    /**
     * Acción del botón Abrir QR y del doble clic en una venta.
     *
     * @param accion acción que abre el QR de la unidad vendida
     */
    public void alAbrirQr(Runnable accion) {
        alAbrirQr = accion;
    }

    /**
     * Controles que se bloquean mientras hay una operación en curso.
     *
     * @return botones Actualizar y Abrir QR y la tabla
     */
    public Componentes controles() {
        return new Componentes(actualizar, abrirQr, tabla);
    }

    /**
     * Controles de la pestaña que el controlador bloquea durante una carga.
     *
     * @param actualizar botón Actualizar
     * @param abrirQr    botón Abrir QR
     * @param tabla      tabla de ventas
     */
    public record Componentes(JButton actualizar, JButton abrirQr, JTable tabla) {
    }
}
