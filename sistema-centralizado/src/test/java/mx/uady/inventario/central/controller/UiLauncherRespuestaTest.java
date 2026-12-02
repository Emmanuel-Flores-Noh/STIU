package mx.uady.inventario.central.controller;

import mx.uady.inventario.central.view.VentanaPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/**
 * RNF-08 del Sistema 1: con un retraso de 3 s en la capa de datos, cambiar de pestaña
 * responde en menos de 200 ms mientras las consultas siguen en curso.
 *
 * <p>Arma la ventana real con {@link UiLauncher#abrirVentana} sobre los servicios en memoria
 * con latencia, que hacen el papel de la base de datos lenta.</p>
 */
class UiLauncherRespuestaTest {

    private static final Duration RETRASO_BD = Duration.ofSeconds(3);
    private static final long LIMITE_RESPUESTA_MS = 200;

    @TempDir
    Path directorioQr;

    @Test
    @Tag("RNF-08")
    @Tag("RNF-12")
    @DisplayName("RNF-08 · Con 3 s de retraso en la BD, cambiar de pestaña responde en menos de 200 ms")
    void cambiarDePestanaRespondeMientrasLaConsultaSigueEnCurso() throws Exception {
        // Necesita pantalla porque construye la ventana real; en un entorno headless no aplica.
        assumeFalse(GraphicsEnvironment.isHeadless(), "Requiere un entorno con pantalla");

        AppContext contexto = ContextoEnMemoria.crear(directorioQr, RETRASO_BD);
        AtomicReference<VentanaPrincipal> ventana = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> ventana.set(UiLauncher.abrirVentana(contexto)));
        try {
            JTabbedPane pestanas = buscar(ventana.get().getContentPane(), JTabbedPane.class);
            JTable tablaProductos = buscar(pestanas.getComponentAt(0), JTable.class);

            // Cada cambio incluye la espera en la cola del hilo de Swing: si una consulta
            // corriera ahí, el cambio tardaría los 3 s del retraso.
            for (int indice : new int[] {1, 2, 0}) {
                long inicio = System.nanoTime();
                SwingUtilities.invokeAndWait(() -> pestanas.setSelectedIndex(indice));
                long transcurridoMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - inicio);

                assertTrue(transcurridoMs < LIMITE_RESPUESTA_MS, "Cambiar a la pestaña "
                        + pestanas.getTitleAt(indice) + " tardó " + transcurridoMs + " ms");
            }

            // La consulta seguía en curso durante los cambios: la tabla aún no tenía filas.
            assertEquals(0, enEdt(tablaProductos::getRowCount),
                    "La carga de productos debía seguir en curso durante los cambios de pestaña");

            // Y termina en segundo plano: la tabla se llena sin intervención.
            long limite = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
            while (enEdt(tablaProductos::getRowCount) == 0 && System.nanoTime() < limite) {
                Thread.sleep(100);
            }
            assertTrue(enEdt(tablaProductos::getRowCount) > 0, "La carga de productos debía terminar");
        } finally {
            SwingUtilities.invokeAndWait(() -> ventana.get().dispose());
        }
    }

    private static <T> T enEdt(java.util.function.Supplier<T> consulta) throws Exception {
        AtomicReference<T> valor = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> valor.set(consulta.get()));
        return valor.get();
    }

    /** Primer componente del tipo pedido dentro del árbol, en orden de profundidad. */
    private static <T extends Component> T buscar(Component raiz, Class<T> tipo) {
        T encontrado = buscarONulo(raiz, tipo);
        if (encontrado == null) {
            throw new AssertionError("No se encontró un " + tipo.getSimpleName() + " en la ventana");
        }
        return encontrado;
    }

    private static <T extends Component> T buscarONulo(Component raiz, Class<T> tipo) {
        if (tipo.isInstance(raiz)) {
            return tipo.cast(raiz);
        }
        if (raiz instanceof Container contenedor) {
            for (Component hijo : contenedor.getComponents()) {
                T encontrado = buscarONulo(hijo, tipo);
                if (encontrado != null) {
                    return encontrado;
                }
            }
        }
        return null;
    }
}
