# Matriz de trazabilidad

Relaciona cada requisito del ERS (RF-01 a RF-58 y RNF-01 a RNF-37) con las clases y los métodos
que lo implementan y con los casos de prueba que lo verifican.

## Sistema 1 (centralizado)

| Requisito | Clase(s) | Método(s) o archivo | Casos de prueba | Estado |
|---|---|---|---|---|
| RF-01 | ProductoController, ProductoDialog, ProductoValidator, ProductoServiceJdbc, ProductoRepository | `ProductoController.guardar`, `ProductoDialog.alGuardar`, `ProductoValidator.errores`, `ProductoValidator.normalizar`, `ProductoValidator.exigirValido`, `ProductoServiceJdbc.guardar`, `ProductoRepository.insertar` | CP-01, CP-02, CP-03 | Cumplido |
| RF-02 | ProductoController, ProductosPanel, ProductoDialog, ProductoServiceJdbc, ProductoRepository | `ProductosPanel.alEditar`, `ProductoController.guardar`, `ProductoServiceJdbc.guardar`, `ProductoRepository.buscar`, `ProductoRepository.actualizar` | CP-02, CP-03, CP-04 | Cumplido |
| RF-03 | ProductoServiceJdbc, HistorialPrecioRepository, Transacciones | `ProductoServiceJdbc.guardar`, `HistorialPrecioRepository.insertar`, `Transacciones.escribir` | CP-05 | Cumplido |
| RF-04 | ProductosPanel, ProductosTableModel, FiltroTexto, ProductoServiceJdbc | `ProductosPanel.mostrarProductos`, `ProductosTableModel.getValueAt`, `FiltroTexto.contiene`, `ProductoServiceJdbc.listarConUnidades` | CP-06 | Cumplido |
| RF-05 | ProductoServiceJdbc, HistorialPrecioRepository | `ProductoServiceJdbc.listarHistorialPrecios`, `HistorialPrecioRepository.listar` | CP-07 | Cumplido parcialmente (ver nota) |
| RF-06 | MercanciaController, MercanciaPanel, RegistroMercanciaForm, MercanciaValidator, MercanciaServiceJdbc, MercanciaRepository | `MercanciaController.registrar`, `MercanciaPanel.alRegistrar`, `MercanciaValidator.normalizarSerie`, `MercanciaServiceJdbc.registrar`, `MercanciaRepository.insertar`, `MercanciaRepository.actualizarRutaQr` | CP-08, CP-09 | Cumplido |
| RF-07 | MercanciaServiceJdbc, MercanciaRepository, SerieDuplicadaException, MercanciaPanel | `MercanciaServiceJdbc.registrar`, `MercanciaRepository.esClaveDuplicada`, `SerieDuplicadaException(String)`, `MercanciaPanel.mostrarErrorSerie` | CP-10 | Cumplido |
| RF-08 | EstadoMercancia, MercanciaServiceJdbc, VentaRepository, MercanciaTableModel | `MercanciaServiceJdbc.registrar`, `VentaRepository.registrarVenta`, `MercanciaTableModel.texto` | CP-08, CP-11 | Cumplido |
| RF-09 | MercanciaController, MercanciaPanel, FiltrosMercanciaBar, MercanciaTableModel, TablaFiltrable, MercanciaServiceJdbc | `MercanciaController.cargar`, `MercanciaPanel.mostrarUnidades`, `MercanciaPanel.filtroProductoSeleccionado`, `MercanciaPanel.filtroEstadoSeleccionado`, `TablaFiltrable.filtrarPorTexto`, `MercanciaServiceJdbc.listar` | CP-12 | Cumplido |
| RF-10 | QrService, QrUtil, QrUnidades | `QrService.generarCodigoQR`, `QrUtil.escribirPng`, `QrUnidades.generar` | CP-13, CP-14 | Cumplido |
| RF-11 | MercanciaController, MercanciaServiceJdbc, QrUnidades, QrVista, QrPreviewDialog | `MercanciaController.verQr`, `MercanciaServiceJdbc.asegurarQr`, `QrUnidades.existe`, `QrVista.mostrar` | CP-15 | Cumplido |
| RF-12 | QrPreviewDialog, QrExportador | `QrPreviewDialog(Window, String, int, String, String)`, `QrExportador.guardar` | CP-16 | Cumplido |
| RF-13 | VentaController, VentaPanel, ConsultasVentaJdbc, CatalogoRepository | `VentaController.cargar`, `VentaPanel.mostrarTiendas`, `VentaPanel.mostrarUsuarios`, `ConsultasVentaJdbc.listarTiendas`, `ConsultasVentaJdbc.listarUsuarios`, `CatalogoRepository.listarTiendas`, `CatalogoRepository.listarUsuarios`; archivo `docker/mariadb/init/02_seed.sql` | CP-17 | Cumplido |
| RF-14 | VentaHistorialController, VentaHistorialPanel, VentaHistorialTableModel, CriteriosHistorialVentas, ConsultasVentaJdbc, VentaRepository | `VentaHistorialController.cargar`, `VentaHistorialController.abrirQr`, `VentaHistorialPanel.mostrarVentas`, `CriteriosHistorialVentas.de`, `CriteriosHistorialVentas.cumple`, `ConsultasVentaJdbc.listarHistorial`, `VentaRepository.listarHistorial` | CP-18, CP-19 | Cumplido |
| RF-15 | VentaController, VentaPanel, Mensajes, VentaService, VentaRepository | `VentaController.vender`, `VentaPanel.alVender`, `Mensajes.confirmar`, `VentaService.registrarVenta`, `VentaRepository.registrarVenta` | CP-20 | Cumplido |
| RF-16 | RegistradorBroker, ConfiguracionServicio, Main | `RegistradorBroker.registrarConReintentos`, `RegistradorBroker.registrarUnaVez`, `RegistradorBroker.iniciarEnSegundoPlano`, `RegistradorBroker.serviciosDelSistema`, `ConfiguracionServicio.desdeEntorno` | CP-21 | Cumplido |
| RF-17 | ActualizarTiendaVentaManejador, VentaService, ParametrosSolicitud, VentaRepository | `ActualizarTiendaVentaManejador.ejecutar`, `VentaService.registrarVenta`, `ParametrosSolicitud.enteroPositivo`, `VentaRepository.registrarVenta` | CP-22, CP-23 | Cumplido |
| RF-18 | VentaRepository, VentaService, ActualizarTiendaVentaManejador | `VentaRepository.registrarVenta` (lectura con `SELECT ... FOR UPDATE`), `VentaService.registrarVenta` | CP-24 | Cumplido |
| RF-19 | ListarTiendasManejador, CatalogoRepository | `ListarTiendasManejador.ejecutar`, `CatalogoRepository.listarTiendas` | CP-25 | Cumplido |
| RF-20 | ListarUsuariosManejador, ConsultasVentaJdbc, CatalogoRepository | `ListarUsuariosManejador.ejecutar`, `ConsultasVentaJdbc.listarUsuariosProveedores`, `CatalogoRepository.listarUsuariosPorRol` | CP-26 | Cumplido |
| RF-21 | ListarInventarioManejador, MercanciaServiceJdbc, MercanciaRepository | `ListarInventarioManejador.ejecutar`, `MercanciaServiceJdbc.listar`, `MercanciaRepository.listar` | CP-27 | Cumplido |
| RF-22 | ObtenerQrManejador, ParametrosSolicitud, MercanciaServiceJdbc, QrService | `ObtenerQrManejador.ejecutar`, `ParametrosSolicitud.textoObligatorio`, `MercanciaServiceJdbc.asegurarQr`, `QrService.obtenerImagenQRBytes` | CP-28 | Cumplido |
| RF-23 | ListarPreciosProductoManejador, ParametrosSolicitud, ProductoServiceJdbc, HistorialPrecioRepository | `ListarPreciosProductoManejador.ejecutar`, `ParametrosSolicitud.enteroPositivo`, `ProductoServiceJdbc.listarHistorialPrecios`, `HistorialPrecioRepository.listar` | CP-29 | Cumplido |
| RF-24 | DespachadorSolicitudes, ManejadorConexionServicio, JsonServicio | `DespachadorSolicitudes.despachar`, `ManejadorConexionServicio.run`, `JsonServicio.deserializarSolicitud`, `JsonServicio.serializarRespuesta` | CP-30 | Cumplido |

## Sistema 2 (cliente)

| Requisito | Clase(s) | Método(s) o archivo | Casos de prueba | Estado |
|---|---|---|---|---|
| RF-25 | | | | |
| RF-26 | | | | |
| RF-27 | | | | |
| RF-28 | | | | |
| RF-29 | | | | |
| RF-30 | | | | |
| RF-31 | | | | |
| RF-32 | | | | |
| RF-33 | | | | |
| RF-34 | | | | |
| RF-35 | | | | |
| RF-36 | | | | |
| RF-37 | | | | |
| RF-38 | | | | |
| RF-39 | | | | |
| RF-40 | | | | |

## Broker

| Requisito | Clase(s) | Método(s) o archivo | Casos de prueba | Estado |
|---|---|---|---|---|
| RF-41 | | | | |
| RF-42 | | | | |
| RF-43 | | | | |
| RF-44 | | | | |
| RF-45 | | | | |
| RF-46 | | | | |
| RF-47 | | | | |
| RF-48 | | | | |
| RF-49 | | | | |
| RF-50 | | | | |
| RF-51 | | | | |
| RF-52 | | | | |
| RF-53 | | | | |
| RF-54 | | | | |
| RF-55 | | | | |
| RF-56 | | | | |
| RF-57 | | | | |
| RF-58 | | | | |

## Requisitos no funcionales

| Requisito | Clase(s) | Método(s) o archivo | Casos de prueba | Estado |
|---|---|---|---|---|
| RNF-01 | ListarInventarioManejador, MercanciaRepository | `ListarInventarioManejador.ejecutar`, `MercanciaRepository.listar` | CP-31 | Cumplido |
| RNF-02 | | | | |
| RNF-03 | | | | |
| RNF-04 | | | | |
| RNF-05 | | | | |
| RNF-06 | | | | |
| RNF-07 | | | | |
| RNF-08 | TareaAsync, UiLauncher | `TareaAsync.ejecutar`, `UiLauncher.iniciar` | CP-32 | |
| RNF-09 | | | | |
| RNF-10 | | | | |
| RNF-11 | | | | |
| RNF-12 | | | | |
| RNF-13 | | | | |
| RNF-14 | ConexionBD, ConfiguracionBD | `ConexionBD.abrir`; archivo `docker/mariadb/init/01_schema.sql` | CP-33 | Cumplido |
| RNF-15 | VentaRepository, VentaService | `VentaRepository.registrarVenta`, `VentaService.registrarVenta` | CP-34 | Cumplido |
| RNF-16 | Transacciones, ProductoServiceJdbc, MercanciaServiceJdbc, QrUnidades | `Transacciones.escribir`, `ProductoServiceJdbc.guardar`, `MercanciaServiceJdbc.registrar`, `QrUnidades.borrarSilenciosamente` | CP-35 | Cumplido |
| RNF-17 | ServidorServicio, ManejadorConexionServicio | `ServidorServicio(int, int, int, DespachadorSolicitudes)`, `ManejadorConexionServicio.run` | CP-36 | Cumplido |
| RNF-18 | ServidorServicio, DespachadorSolicitudes, Main | `Main.main`, `DespachadorSolicitudes.despachar` | CP-37 | Cumplido |
| RNF-19 | | | | |
| RNF-20 | | | | |
| RNF-21 | | | | |
| RNF-22 | | | | |
| RNF-23 | | | | |
| RNF-24 | | | | |
| RNF-25 | | | | |
| RNF-26 | QrService, MercanciaServiceJdbc | `QrService.generarCodigoQR`, `MercanciaServiceJdbc.registrar` | CP-14 | Cumplido |
| RNF-27 | ConfiguracionBD, ListarInventarioManejador, ObtenerQrManejador, DespachadorSolicitudes | `ConfiguracionBD.desdeEntorno`, `ListarInventarioManejador.ejecutar`, `ObtenerQrManejador.ejecutar`, `DespachadorSolicitudes.despachar` | CP-38 | Cumplido |
| RNF-28 | | | | |
| RNF-29 | | | | |
| RNF-30 | ProductoDialog, ProductoValidator, MercanciaPanel, RegistroMercanciaForm, Mensajes | `ProductoValidator.errores`, `MercanciaPanel.mostrarErrorSerie`, `Mensajes.mostrarError` | CP-03, CP-09, CP-10, CP-14 | Cumplido |
| RNF-31 | | | | |
| RNF-32 | | | | |
| RNF-33 | | | | |
| RNF-34 | ConexionBD | Archivo `docker/mariadb/init/02_seed.sql` | CP-33 | Cumplido |
| RNF-35 | | | | |
| RNF-36 | AppContext, QrService | `AppContext.directorioQr`; archivo `docker-compose.yml` (volumen `qr_storage`) | CP-39 | Cumplido |
| RNF-37 | | | | |

## Nota sobre RF-05

**RF-05 (Cumplido parcialmente):** el historial de precios se obtiene con
`ProductoServiceJdbc.listarHistorialPrecios` y CP-07 verifica su orden y la lista vacía, pero la
interfaz del Sistema 1 no tiene una pantalla donde el administrador lo consulte. Hoy solo está
disponible por la operación remota `listarPreciosProducto` (RF-23).
