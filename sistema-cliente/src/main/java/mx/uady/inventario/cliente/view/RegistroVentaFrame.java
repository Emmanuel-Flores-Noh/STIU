package mx.uady.inventario.cliente.view;

import com.formdev.flatlaf.FlatClientProperties;
import mx.uady.inventario.cliente.controller.RegistroVentaController;
import mx.uady.inventario.cliente.controller.VentaOperaciones;
import mx.uady.inventario.cliente.controller.VistaController;
import mx.uady.inventario.cliente.model.*;
import mx.uady.inventario.cliente.view.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Ventana principal modularizada para el registro de ventas del proveedor.
 * Compone la barra de herramientas y filtros, la tabla de inventario disponible y el formulario de venta,
 * delegando la visualización modal a los diálogos de QR e historial de precios.
 */
public class RegistroVentaFrame extends JFrame implements VistaController {

    /** Campo de texto para filtrar mercancía por serie o producto. */
    private final JTextField txtBuscarMercancia = new JTextField(20);
    /** Botón para refrescar los catálogos y el inventario. */
    private final JButton btnRefrescar = new JButton("Actualizar Listas");
    /** Etiqueta que muestra el estado actual de carga. */
    private final JLabel lblIndicadorCarga = new JLabel("Listo");
    /** Tabla de mercancía disponible. */
    private final MercanciaTabla tabla = new MercanciaTabla(txtBuscarMercancia);
    /** Formulario para capturar los datos de la venta. */
    private final VentaFormulario formulario = new VentaFormulario();
    /** Gestor de diálogos modales de la vista. */
    private final transient OperacionDialog dialogos = new OperacionDialog(this);

    /** Controlador que atiende las acciones de venta. */
    private transient VentaOperaciones operaciones = VentaOperaciones.OPERACIONES_BASE;
    /** Indica si hay una operación en curso para bloquear controles. */
    private transient boolean cargando;

    /**
     * Construye la ventana principal e inicializa sus paneles y gestores de eventos.
     * Hasta que se asigne el controlador con {@link #setOperaciones(VentaOperaciones)},
     * los eventos de usuario operan sobre la implementación base nula.
     *
     * <p>Requisito: RF-25.</p>
     */
    public RegistroVentaFrame() {
        super("Sistema Proveedor - Registro de Ventas (UADY)");
        setSize(950, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        add(crearPanelPrincipal());
        conectarEventos();
        actualizarHabilitacion();
    }

    /**
     * Conecta la ventana con el controlador que atiende sus acciones de negocio.
     *
     * <p>Requisito: RNF-23.</p>
     *
     * @param operaciones controlador de la pantalla
     */
    public void setOperaciones(VentaOperaciones operaciones) {
        this.operaciones = operaciones != null ? operaciones : VentaOperaciones.OPERACIONES_BASE;
    }

    /**
     * Obtiene la tabla de inventario (útil para pruebas unitarias y de interfaz).
     *
     * <p>Requisito: RF-26.</p>
     *
     * @return componente con la tabla de inventario
     */
    public MercanciaTabla getTablaMercancia() {
        return tabla;
    }

    private JPanel crearPanelPrincipal() {
        JPanel norte = new JPanel(new BorderLayout(10, 15));
        norte.add(crearPanelTitulo(), BorderLayout.NORTH);
        norte.add(crearBarraHerramientas(), BorderLayout.SOUTH);

        JPanel principal = new JPanel(new BorderLayout(15, 15));
        principal.setBorder(new EmptyBorder(20, 20, 20, 20));
        principal.add(norte, BorderLayout.NORTH);
        principal.add(tabla, BorderLayout.CENTER);
        principal.add(formulario, BorderLayout.SOUTH);
        return principal;
    }

    /**
     * Crea el panel que contiene el titulo principal y subtitulo
     * @return Panel con el titulo y subtitulo
     */
    private JPanel crearPanelTitulo() {
        JLabel titulo = new JLabel("Módulo de Proveedor - Registro y Trazabilidad de Ventas");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        JLabel subtitulo = new JLabel("Seleccione una unidad disponible, verifique su código QR con doble clic y registre la venta.");
        subtitulo.setForeground(new Color(110, 110, 110));
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.add(titulo, BorderLayout.NORTH);
        panel.add(subtitulo, BorderLayout.SOUTH);
        return panel;
    }

    /** Barra con búsqueda, botón de actualizar y barra de estado. El campo de búsqueda nunca se deshabilita (RNF-08). */
    private JPanel crearBarraHerramientas() {
        txtBuscarMercancia.setName("txtBuscarMercancia");
        txtBuscarMercancia.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Buscar por serie o producto...");
        btnRefrescar.setName("btnRefrescar");
        lblIndicadorCarga.setName("lblIndicadorCarga");
        lblIndicadorCarga.setForeground(new Color(100, 100, 100));

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        busqueda.add(new JLabel("Filtrar:"));
        busqueda.add(txtBuscarMercancia);
        busqueda.add(btnRefrescar);

        JPanel estado = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        estado.add(new JLabel("Estado:"));
        estado.add(lblIndicadorCarga);

        JPanel barra = new JPanel(new BorderLayout(10, 0));
        barra.add(busqueda, BorderLayout.WEST);
        barra.add(estado, BorderLayout.EAST);
        return barra;
    }

    /**
     * Conecta los componentes a eventos
     */
    private void conectarEventos() {
        btnRefrescar.addActionListener(e -> operaciones.cargarListas());
        tabla.setAlCambiarSeleccion(this::actualizarHabilitacion);
        tabla.setAlDobleClic(unidad -> operaciones.consultarQr(unidad.getNumeroSerie()));
        formulario.setAlCambiarSeleccion(this::actualizarHabilitacion);
        formulario.setAlRegistrar(() -> operaciones.registrarVenta(
                tabla.getUnidadSeleccionada(), formulario.getTienda(), formulario.getUsuario()));
        formulario.setAlVerHistorial(() -> {
            MercanciaDTO unidad = tabla.getUnidadSeleccionada();
            if (unidad != null) {
                operaciones.consultarHistorialPrecios(unidad.getIdProducto());
            }
        });
    }

    /** Habilita el registro solo con unidad, tienda y usuario elegidos, y el historial con una unidad elegida. */
    private void actualizarHabilitacion() {
        MercanciaDTO unidad = tabla.getUnidadSeleccionada();
        boolean completa = RegistroVentaController.esVentaCompleta(unidad, formulario.getTienda(), formulario.getUsuario());
        formulario.setRegistrarHabilitado(!cargando && completa);
        formulario.setHistorialHabilitado(!cargando && unidad != null && unidad.getIdProducto() != null);
    }

    @Override
    public void mostrarIndicadorCarga(String mensaje, boolean cargando) {
        this.cargando = cargando;
        lblIndicadorCarga.setText(mensaje);
        btnRefrescar.setEnabled(!cargando);
        formulario.setSelectoresHabilitados(!cargando);
        actualizarHabilitacion();
    }

    @Override
    public void actualizarListasCombos(List<TiendaDTO> tiendas, List<UsuarioDTO> usuarios) {
        formulario.actualizarCatalogos(tiendas, usuarios);
        actualizarHabilitacion();
    }

    @Override
    public void actualizarTablaMercancia(List<MercanciaDTO> unidades) {
        tabla.reemplazarUnidades(unidades);
        actualizarHabilitacion();
    }

    @Override
    public void limpiarFormulario() {
        tabla.limpiarSeleccion();
        formulario.limpiar();
        txtBuscarMercancia.setText("");
        actualizarHabilitacion();
    }

    @Override
    public void mostrarMensajeExito(String mensaje) {
        dialogos.exito(mensaje);
    }

    @Override
    public void mostrarMensajeError(String mensaje) {
        dialogos.error(mensaje);
    }

    @Override
    public void mostrarDialogoReintentar(String tipoError, String mensaje, Runnable reintento) {
        if (dialogos.preguntarReintento(tipoError, mensaje)) {
            reintento.run();
        }
    }

    @Override
    public void mostrarQr(QrDTO qr) {
        new QrPreviewDialog(this, qr).setVisible(true);
    }

    @Override
    public void mostrarHistorialPrecios(PrecioHistorialDTO historial) {
        new HistorialPrecioDialog(this, historial).setVisible(true);
    }
}