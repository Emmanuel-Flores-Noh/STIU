package mx.uady.inventario.central.view;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

/**
 * Ventana principal del Administrador del Sistema 1.
 * Agrupa en pestañas las pantallas de Productos, Mercancía y Ventas.
 *
 * @serial exclude Componente de Swing que no se serializa.
 */
public class VentanaPrincipal extends JFrame {

    private final JTabbedPane pestanas = new JTabbedPane();

    /** Crea la ventana con las pestañas Productos, Mercancía y Ventas aún vacías. */
    public VentanaPrincipal() {
        super("Inventario UADY - Administrador");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));

        // Las pantallas reales sustituyen a estos marcadores en fases posteriores.
        pestanas.addTab("Productos", marcador("Pantalla de productos (en construcción)"));
        pestanas.addTab("Mercancía", marcador("Pantalla de mercancía (en construcción)"));
        pestanas.addTab("Ventas", marcador("Pantalla de ventas (Issue #4)"));

        getContentPane().add(pestanas, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    /**
     * Sustituye el contenido de una pestaña existente por su pantalla real.
     *
     * @param titulo    título de la pestaña: «Productos», «Mercancía» o «Ventas»
     * @param contenido pantalla que se muestra en esa pestaña
     * @throws IllegalArgumentException si no existe una pestaña con ese título
     */
    public void setPestana(String titulo, JComponent contenido) {
        int indice = pestanas.indexOfTab(titulo);
        if (indice < 0) {
            throw new IllegalArgumentException("No existe la pestaña: " + titulo);
        }
        pestanas.setComponentAt(indice, contenido);
    }

    private static JComponent marcador(String texto) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(texto, SwingConstants.CENTER), BorderLayout.CENTER);
        return panel;
    }
}
