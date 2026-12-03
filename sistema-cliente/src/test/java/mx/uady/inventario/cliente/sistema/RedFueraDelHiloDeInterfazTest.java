package mx.uady.inventario.cliente.sistema;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import mx.uady.inventario.cliente.controller.EjecutorAsincrono;
import mx.uady.inventario.cliente.controller.RegistroVentaController;
import mx.uady.inventario.cliente.controller.VistaController;
import mx.uady.inventario.cliente.model.MercanciaDTO;
import mx.uady.inventario.cliente.model.TiendaDTO;
import mx.uady.inventario.cliente.model.UsuarioDTO;
import mx.uady.inventario.cliente.network.ClienteTCP;
import mx.uady.inventario.cliente.network.VentaService;
import mx.uady.inventario.common.servicio.Operaciones;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RNF-12 (CP-107): el Sistema 2 hace sus llamadas de red con {@code SwingWorker}, fuera del hilo
 * de la interfaz, y la vista solo se actualiza desde ese hilo.
 *
 * <p>Usa el controlador y el {@link EjecutorAsincrono} reales; solo se sustituye la red por un
 * {@link ClienteTCP} que tarda 300 ms en responder y anota en qué hilo se le llamó.</p>
 */
class RedFueraDelHiloDeInterfazTest {

    private static final long RETRASO_RED_MS = 300;

    @Test
    @Tag("RNF-12")
    @DisplayName("RNF-12 · Las llamadas de red del Sistema 2 corren fuera del EDT y la vista se actualiza en el EDT")
    void lasLlamadasDeRedCorrenFueraDelHiloDeInterfaz() throws Exception {
        List<String> hilosDeRed = new CopyOnWriteArrayList<>();
        List<String> llamadasVistaFueraDelEdt = new CopyOnWriteArrayList<>();
        CountDownLatch listasCargadas = new CountDownLatch(1);
        CountDownLatch ventaRegistrada = new CountDownLatch(1);

        ClienteTCP red = new ClienteTCP("localhost", 1, 1_000) {
            @Override
            public JsonElement invocar(String servicio, String operacion, JsonObject parametros) {
                hilosDeRed.add(operacion + "@" + (SwingUtilities.isEventDispatchThread() ? "EDT" : Thread.currentThread().getName()));
                try {
                    Thread.sleep(RETRASO_RED_MS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                if (Operaciones.ACTUALIZAR_TIENDA_VENTA.equals(operacion)) {
                    JsonObject venta = new JsonObject();
                    venta.addProperty("fecha_venta", "2026-12-02T10:00:00");
                    return venta;
                }
                return new JsonArray();
            }
        };

        VistaController vista = (VistaController) Proxy.newProxyInstance(
                VistaController.class.getClassLoader(), new Class<?>[]{VistaController.class},
                (proxy, metodo, args) -> {
                    if (metodo.getDeclaringClass() == Object.class) {
                        return metodo.invoke(this, args);
                    }
                    if (!SwingUtilities.isEventDispatchThread()) {
                        llamadasVistaFueraDelEdt.add(metodo.getName());
                    }
                    if (metodo.getName().equals("actualizarTablaMercancia")) {
                        listasCargadas.countDown();
                    }
                    if (metodo.getName().equals("mostrarMensajeExito")) {
                        ventaRegistrada.countDown();
                    }
                    return null;
                });

        RegistroVentaController controlador = new RegistroVentaController(
                vista, new VentaService(red), EjecutorAsincrono.swing());

        // El encargado pulsa "Actualizar listas" y "Registrar venta" desde la interfaz (EDT).
        long[] bloqueoEdtMs = new long[2];
        SwingUtilities.invokeAndWait(() -> {
            long inicio = System.nanoTime();
            controlador.cargarListas();
            bloqueoEdtMs[0] = (System.nanoTime() - inicio) / 1_000_000;
        });
        assertTrue(listasCargadas.await(10, TimeUnit.SECONDS), "Las listas no terminaron de cargarse");

        SwingUtilities.invokeAndWait(() -> {
            long inicio = System.nanoTime();
            controlador.registrarVenta(new MercanciaDTO("SN-UADY-0001", 1, "Laptop", "EN_ALMACEN"),
                    new TiendaDTO(1L, "Almacen Central UADY", "Calle 60"), new UsuarioDTO(2L, "Carlos", "Mendez"));
            bloqueoEdtMs[1] = (System.nanoTime() - inicio) / 1_000_000;
        });
        assertTrue(ventaRegistrada.await(10, TimeUnit.SECONDS), "La venta no se registró");

        assertTrue(hilosDeRed.size() >= 4, "Se esperaban 3 consultas de catálogos y la venta: " + hilosDeRed);
        assertTrue(hilosDeRed.stream().anyMatch(h -> h.startsWith(Operaciones.ACTUALIZAR_TIENDA_VENTA)), hilosDeRed.toString());
        assertFalse(hilosDeRed.stream().anyMatch(h -> h.endsWith("@EDT")), "Hubo llamadas de red en el EDT: " + hilosDeRed);
        assertTrue(llamadasVistaFueraDelEdt.isEmpty(), "La vista se actualizó fuera del EDT: " + llamadasVistaFueraDelEdt);
        // La red tarda 300 ms; si se llamara en el EDT, el clic lo bloquearía al menos ese tiempo.
        assertTrue(bloqueoEdtMs[0] < RETRASO_RED_MS && bloqueoEdtMs[1] < RETRASO_RED_MS,
                "El EDT quedó bloqueado " + bloqueoEdtMs[0] + " ms y " + bloqueoEdtMs[1] + " ms");
    }
}
