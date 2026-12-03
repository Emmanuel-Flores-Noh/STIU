package mx.uady.inventario.central.network;

import com.google.gson.JsonObject;
import mx.uady.inventario.central.model.ProductoConUnidades;
import mx.uady.inventario.central.model.VentaHistorial;
import mx.uady.inventario.central.service.ConsultasVentaService;
import mx.uady.inventario.central.service.ProductoService;
import mx.uady.inventario.central.service.QrService;
import mx.uady.inventario.central.service.VentaService;
import mx.uady.inventario.central.service.memoria.AlmacenMemoria;
import mx.uady.inventario.central.service.memoria.MercanciaServiceMemoria;
import mx.uady.inventario.central.service.memoria.ProductoServiceMemoria;
import mx.uady.inventario.central.service.memoria.VentasMemoria;
import mx.uady.inventario.common.contrato.EstadoRespuesta;
import mx.uady.inventario.common.contrato.Respuesta;
import mx.uady.inventario.common.contrato.Solicitud;
import mx.uady.inventario.common.modelo.HistorialPrecio;
import mx.uady.inventario.common.modelo.Producto;
import mx.uady.inventario.common.modelo.TiendaAlmacen;
import mx.uady.inventario.common.modelo.Usuario;
import mx.uady.inventario.common.servicio.Operaciones;
import mx.uady.inventario.common.servicio.Servicios;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * RNF-27: las respuestas remotas del Sistema 1 no incluyen rutas del sistema de archivos ni
 * credenciales, y el código fuente no contiene contraseñas escritas.
 *
 * <p>Ejecuta las seis operaciones del contrato con los datos de {@code 02_seed.sql} en memoria
 * y revisa el JSON tal como se envía por la red.</p>
 */
class RespuestasSinDatosSensiblesTest {

    /** Rol «Proveedor Sistema 2» del seed. */
    private static final int ID_ROL_PROVEEDOR = 2;

    @TempDir
    Path directorioQr;

    private DespachadorSolicitudes despachador;

    @BeforeEach
    void preparar() {
        AlmacenMemoria almacen = AlmacenMemoria.conDatosDeEjemplo(Duration.ZERO);
        VentasMemoria ventas = new VentasMemoria(almacen);
        despachador = DespachadorSolicitudes.estandar(new VentaService(ventas), conProveedores(ventas),
                new MercanciaServiceMemoria(almacen, new QrService(directorioQr)),
                conHistorial(new ProductoServiceMemoria(almacen), almacen), new QrService(directorioQr));
    }

    @Test
    @Tag("RNF-27")
    @Tag("RF-19")
    @Tag("RF-20")
    @Tag("RF-21")
    @Tag("RF-22")
    @Tag("RF-23")
    @Tag("RF-17")
    @DisplayName("RNF-27 · Ninguna operación remota devuelve rutas de archivos ni credenciales")
    void ningunaOperacionDevuelveRutasNiCredenciales() {
        Map<String, Solicitud> solicitudes = Map.of(
                "listarTiendas", solicitud(Servicios.GESTOR_TIENDAS, Operaciones.LISTAR_TIENDAS, null),
                "listarUsuarios", solicitud(Servicios.GESTOR_TIENDAS, Operaciones.LISTAR_USUARIOS, null),
                "listarInventario", solicitud(Servicios.INVENTARIO, Operaciones.LISTAR_INVENTARIO, null),
                "obtenerQr", solicitud(Servicios.INVENTARIO, Operaciones.OBTENER_QR,
                        parametros("numero_serie", "SN-UADY-0001")),
                "listarPreciosProducto", solicitud(Servicios.GESTOR_PRECIOS, Operaciones.LISTAR_PRECIOS_PRODUCTO,
                        parametros("id_producto", 1)),
                "actualizarTiendaVenta", solicitud(Servicios.GESTOR_TIENDAS, Operaciones.ACTUALIZAR_TIENDA_VENTA,
                        venta("SN-UADY-0003", 1, 2)));

        solicitudes.forEach((operacion, solicitud) -> {
            Respuesta respuesta = despachador.despachar(solicitud);
            // Solo cuenta si la operación respondió con datos reales.
            assertEquals(EstadoRespuesta.EXITO, respuesta.getEstado(), operacion + ": " + respuesta.getMensajeError());
            revisar(operacion, JsonServicio.serializarRespuesta(respuesta));
        });
    }

    @Test
    @Tag("RNF-27")
    @Tag("RF-24")
    @DisplayName("RNF-27 · Las respuestas de error tampoco revelan rutas de archivos")
    void lasRespuestasDeErrorNoRevelanRutas() {
        List<Solicitud> errores = List.of(
                solicitud(Servicios.INVENTARIO, Operaciones.OBTENER_QR, parametros("numero_serie", "NO-EXISTE")),
                solicitud(Servicios.GESTOR_PRECIOS, Operaciones.LISTAR_PRECIOS_PRODUCTO, parametros("id_producto", 999)),
                solicitud(Servicios.GESTOR_TIENDAS, Operaciones.ACTUALIZAR_TIENDA_VENTA, venta("SN-UADY-0002", 1, 2)));

        for (Solicitud solicitud : errores) {
            Respuesta respuesta = despachador.despachar(solicitud);
            assertEquals(EstadoRespuesta.ERROR, respuesta.getEstado());
            revisar(solicitud.getNombreOperacion(), JsonServicio.serializarRespuesta(respuesta));
        }
    }

    @Test
    @Tag("RNF-27")
    @Tag("RNF-13")
    @DisplayName("RNF-27 · El código de sistema-centralizado no contiene contraseñas escritas")
    void elCodigoNoContieneContrasenasEscritas() throws IOException {
        // Asignación de un texto a algo llamado password, contraseña o clave. Se permiten los
        // nombres de variables de entorno (p. ej. "DB_PASSWORD"), que no son secretos.
        Pattern asignacion = Pattern.compile(
                "(?i)(password|passwd|pwd|contrase(n|ñ)a|clave)\\w*\\s*[=:]\\s*\"([^\"]*)\"");
        List<String> hallazgos = new ArrayList<>();
        try (Stream<Path> fuentes = Files.walk(Path.of("src", "main"))) {
            for (Path fuente : fuentes.filter(Files::isRegularFile).toList()) {
                Matcher m = asignacion.matcher(Files.readString(fuente, StandardCharsets.UTF_8));
                while (m.find()) {
                    if (!m.group(3).matches("[A-Z_]+")) {
                        hallazgos.add(fuente + ": " + m.group());
                    }
                }
            }
        }
        assertEquals(List.of(), hallazgos);
    }

    /** Ni la carpeta de los QR, ni nombres de PNG, ni campos de ruta o contraseña. */
    private void revisar(String operacion, String json) {
        String carpeta = directorioQr.getFileName().toString();
        assertFalse(json.contains(carpeta), operacion + " incluye la carpeta de QR: " + json);
        assertFalse(json.contains(".png"), operacion + " incluye el nombre de un PNG: " + json);
        assertFalse(json.toLowerCase().contains("ruta"), operacion + " incluye una ruta: " + json);
        assertFalse(json.toLowerCase().matches("(?s).*(password|contrase).*"),
                operacion + " incluye una credencial: " + json);
    }

    private static Solicitud solicitud(String servicio, String operacion, JsonObject parametros) {
        return Solicitud.crear("rnf27-" + operacion, servicio, operacion, parametros);
    }

    private static JsonObject parametros(String nombre, Object valor) {
        JsonObject parametros = new JsonObject();
        if (valor instanceof Number numero) {
            parametros.addProperty(nombre, numero);
        } else {
            parametros.addProperty(nombre, valor.toString());
        }
        return parametros;
    }

    private static JsonObject venta(String serie, int idTienda, int idUsuario) {
        JsonObject parametros = parametros("numero_serie", serie);
        parametros.addProperty("id_tienda", idTienda);
        parametros.addProperty("id_usuario", idUsuario);
        return parametros;
    }

    /** Las ventas en memoria con la consulta de proveedores que usa listarUsuarios (RF-20). */
    private static ConsultasVentaService conProveedores(VentasMemoria ventas) {
        return new ConsultasVentaService() {
            @Override
            public List<VentaHistorial> listarHistorial() {
                return ventas.listarHistorial();
            }

            @Override
            public List<TiendaAlmacen> listarTiendas() {
                return ventas.listarTiendas();
            }

            @Override
            public List<Usuario> listarUsuarios() {
                return ventas.listarUsuarios();
            }

            @Override
            public List<Usuario> listarUsuariosProveedores() {
                return ventas.listarUsuarios().stream().filter(u -> u.idRol() == ID_ROL_PROVEEDOR).toList();
            }
        };
    }

    /** Los productos en memoria con la consulta de historial que usa listarPreciosProducto (RF-23). */
    private static ProductoService conHistorial(ProductoServiceMemoria productos, AlmacenMemoria almacen) {
        return new ProductoService() {
            @Override
            public List<ProductoConUnidades> listarConUnidades() {
                return productos.listarConUnidades();
            }

            @Override
            public Producto guardar(Producto producto) {
                return productos.guardar(producto);
            }

            @Override
            public List<HistorialPrecio> listarHistorialPrecios(int idProducto) {
                return almacen.historial(idProducto);
            }
        };
    }
}
