package mx.uady.inventario.central.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import mx.uady.inventario.common.modelo.Producto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ProductoDialogTest {

    @Test
    @Tag("RF-01")
    @Tag("RNF-30")
    @DisplayName("RF-01, RNF-30 · Interpreta precios escritos de formas habituales")
    void interpretaPreciosEscritosDeFormasHabituales() {
        assertEquals(new BigDecimal("1250.50"), ProductoDialog.parsearPrecio("1250.50"));
        assertEquals(new BigDecimal("1250.50"), ProductoDialog.parsearPrecio(" $1,250.50 "));
        assertEquals(new BigDecimal("1250000"), ProductoDialog.parsearPrecio("1,250,000"));
        assertEquals(new BigDecimal("-3"), ProductoDialog.parsearPrecio("-3"));
    }

    @Test
    @Tag("RF-01")
    @Tag("RNF-30")
    @DisplayName("RF-01, RNF-30 · Rechaza textos que no son precios")
    void rechazaTextosQueNoSonPrecios() {
        assertNull(ProductoDialog.parsearPrecio(""));
        assertNull(ProductoDialog.parsearPrecio("   "));
        assertNull(ProductoDialog.parsearPrecio(null));
        assertNull(ProductoDialog.parsearPrecio("abc"));
        assertNull(ProductoDialog.parsearPrecio("1.2.3"));
    }

    @Test
    @Tag("RF-01")
    @Tag("RNF-30")
    @DisplayName("RF-01, RNF-30 · No confunde la coma decimal con el separador de miles")
    void noConfundeLaComaDecimalConSeparadorDeMiles() {
        // "1250,50" es ambiguo: se rechaza en lugar de interpretarlo como 125050.
        assertNull(ProductoDialog.parsearPrecio("1250,50"));
        assertNull(ProductoDialog.parsearPrecio("12,50"));
    }

    @ParameterizedTest(name = "nombre de {0} caracteres y precio {1}: {2}")
    @CsvSource(delimiter = '|', value = {
            "0   | 10.00        | El nombre es obligatorio.",
            "151 | 10.00        | El nombre admite como máximo 150 caracteres.",
            "5   | 0            | El precio debe ser mayor que 0.",
            "5   | 0.001        | El precio admite como máximo 2 decimales.",
            "5   | 100000000.00 | El precio no puede ser mayor que 99999999.99."})
    @Tag("RF-01")
    @Tag("RF-02")
    @Tag("RNF-30")
    @DisplayName("RF-01, RF-02, RNF-30 · Un dato inválido muestra su mensaje junto al campo y no guarda")
    void unDatoInvalidoMuestraSuMensajeJuntoAlCampoYNoGuarda(int largoNombre, String precio, String mensaje)
            throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Requiere un entorno con pantalla");
        AtomicReference<Producto> guardado = new AtomicReference<>();

        enEdt(() -> {
            ProductoDialog dialogo = new ProductoDialog(null, null);
            dialogo.alGuardar(guardado::set);
            Component[] controles = dialogo.controles();
            JTextField campoNombre = (JTextField) controles[0];
            JTextField campoPrecio = (JTextField) controles[2];
            campoNombre.setText("a".repeat(largoNombre));
            campoPrecio.setText(precio);

            ((JButton) controles[3]).doClick();

            boolean esDelNombre = mensaje.startsWith("El nombre");
            JTextField campoConError = esDelNombre ? campoNombre : campoPrecio;
            JTextField campoSinError = esDelNombre ? campoPrecio : campoNombre;
            assertEquals(mensaje, errorJuntoA(campoConError).getText());
            assertEquals("error", campoConError.getClientProperty("JComponent.outline"));
            assertTrue(errorJuntoA(campoSinError).getText().isBlank());
            dialogo.dispose();
        });

        assertNull(guardado.get(), "Con un dato inválido no se debe guardar nada");
    }

    @ParameterizedTest(name = "nombre de {0} caracteres y precio {1}")
    @CsvSource(delimiter = '|', value = {
            "150 | 99999999.99",
            "1   | 0.01"})
    @Tag("RF-01")
    @Tag("RF-02")
    @DisplayName("RF-01, RF-02 · Acepta los valores límite del nombre y del precio")
    void aceptaLosValoresLimiteDelNombreYDelPrecio(int largoNombre, String precio) throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Requiere un entorno con pantalla");
        AtomicReference<Producto> guardado = new AtomicReference<>();

        enEdt(() -> {
            ProductoDialog dialogo = new ProductoDialog(null, null);
            dialogo.alGuardar(guardado::set);
            Component[] controles = dialogo.controles();
            ((JTextField) controles[0]).setText("a".repeat(largoNombre));
            ((JTextField) controles[2]).setText(precio);
            ((JButton) controles[3]).doClick();
            dialogo.dispose();
        });

        assertEquals("a".repeat(largoNombre), guardado.get().nombre());
        assertEquals(0, new BigDecimal(precio).compareTo(guardado.get().precioActual()));
    }

    /** Etiqueta de error colocada justo debajo del campo, en la misma columna del formulario. */
    private static JLabel errorJuntoA(JComponent campo) {
        Container formulario = campo.getParent();
        GridBagLayout layout = (GridBagLayout) formulario.getLayout();
        GridBagConstraints delCampo = layout.getConstraints(campo);
        for (Component componente : formulario.getComponents()) {
            GridBagConstraints c = layout.getConstraints(componente);
            if (componente instanceof JLabel etiqueta
                    && c.gridx == delCampo.gridx && c.gridy == delCampo.gridy + 1) {
                return etiqueta;
            }
        }
        throw new AssertionError("No hay una etiqueta de error debajo del campo");
    }

    private static void enEdt(Runnable prueba) throws Exception {
        AtomicReference<Throwable> fallo = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            try {
                prueba.run();
            } catch (Throwable t) {
                fallo.set(t);
            }
        });
        if (fallo.get() instanceof Error error) {
            throw error;
        }
        if (fallo.get() != null) {
            throw new AssertionError(fallo.get());
        }
    }
}
