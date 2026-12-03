<style>
@page { size: letter landscape; margin: 0.6in; }
table { width: 100%; margin-left: 0; table-layout: auto; font-size: 8.5pt; line-height: 1.35; }
th, td { padding: 4pt 5pt; }
td code, th code { font-size: 7.5pt; padding: 1px 2px; overflow-wrap: anywhere; }
tr { page-break-inside: avoid; }
/* Tablas de casos de prueba (9 columnas): ancho de cada columna */
th:nth-child(1):nth-last-child(9) { width: 5%; }
th:nth-child(2):nth-last-child(8) { width: 6%; }
th:nth-child(3):nth-last-child(7) { width: 11%; }
th:nth-child(4):nth-last-child(6) { width: 19%; }
th:nth-child(5):nth-last-child(5) { width: 19%; }
th:nth-child(6):nth-last-child(4) { width: 19%; }
th:nth-child(7):nth-last-child(3) { width: 6%; }
th:nth-child(8):nth-last-child(2) { width: 8%; }
th:nth-child(9):nth-last-child(1) { width: 7%; }
</style>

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
| RF-11 | MercanciaController, MercanciaServiceJdbc, QrUnidades, QrVista, QrPreviewDialog | `MercanciaController.verQr`, `MercanciaServiceJdbc.asegurarQr`, `QrUnidades.existe`, `QrVista.mostrar` | CP-15, CP-120 | Cumplido |
| RF-12 | QrPreviewDialog, QrExportador | `QrPreviewDialog(Window, String, int, String, String)`, `QrExportador.guardar` | CP-16 | Cumplido |
| RF-13 | VentaController, VentaPanel, ConsultasVentaJdbc, CatalogoRepository | `VentaController.cargar`, `VentaPanel.mostrarTiendas`, `VentaPanel.mostrarUsuarios`, `ConsultasVentaJdbc.listarTiendas`, `ConsultasVentaJdbc.listarUsuarios`, `CatalogoRepository.listarTiendas`, `CatalogoRepository.listarUsuarios`; archivo `docker/mariadb/init/02_seed.sql` | CP-17, CP-121 | Cumplido |
| RF-14 | VentaHistorialController, VentaHistorialPanel, VentaHistorialTableModel, CriteriosHistorialVentas, ConsultasVentaJdbc, VentaRepository | `VentaHistorialController.cargar`, `VentaHistorialController.abrirQr`, `VentaHistorialPanel.mostrarVentas`, `CriteriosHistorialVentas.de`, `CriteriosHistorialVentas.cumple`, `ConsultasVentaJdbc.listarHistorial`, `VentaRepository.listarHistorial` | CP-18, CP-19 | Cumplido |
| RF-15 | VentaController, VentaPanel, Mensajes, VentaService, VentaRepository | `VentaController.vender`, `VentaPanel.alVender`, `Mensajes.confirmar`, `VentaService.registrarVenta`, `VentaRepository.registrarVenta` | CP-20 | Cumplido |
| RF-16 | RegistradorBroker, ConfiguracionServicio, Main | `RegistradorBroker.registrarConReintentos`, `RegistradorBroker.registrarUnaVez`, `RegistradorBroker.iniciarEnSegundoPlano`, `RegistradorBroker.serviciosDelSistema`, `ConfiguracionServicio.desdeEntorno` | CP-21 | Cumplido |
| RF-17 | ActualizarTiendaVentaManejador, VentaService, ParametrosSolicitud, VentaRepository | `ActualizarTiendaVentaManejador.ejecutar`, `VentaService.registrarVenta`, `ParametrosSolicitud.enteroPositivo`, `VentaRepository.registrarVenta` | CP-22, CP-23 | Cumplido |
| RF-18 | VentaRepository, VentaService, ActualizarTiendaVentaManejador | `VentaRepository.registrarVenta` (lectura con `SELECT ... FOR UPDATE`), `VentaService.registrarVenta` | CP-24, CP-101 | Cumplido |
| RF-19 | ListarTiendasManejador, CatalogoRepository | `ListarTiendasManejador.ejecutar`, `CatalogoRepository.listarTiendas` | CP-25, CP-122 | Cumplido |
| RF-20 | ListarUsuariosManejador, ConsultasVentaJdbc, CatalogoRepository | `ListarUsuariosManejador.ejecutar`, `ConsultasVentaJdbc.listarUsuariosProveedores`, `CatalogoRepository.listarUsuariosPorRol` | CP-26, CP-122 | Cumplido |
| RF-21 | ListarInventarioManejador, MercanciaServiceJdbc, MercanciaRepository | `ListarInventarioManejador.ejecutar`, `MercanciaServiceJdbc.listar`, `MercanciaRepository.listar` | CP-27, CP-122 | Cumplido |
| RF-22 | ObtenerQrManejador, ParametrosSolicitud, MercanciaServiceJdbc, QrService | `ObtenerQrManejador.ejecutar`, `ParametrosSolicitud.textoObligatorio`, `MercanciaServiceJdbc.asegurarQr`, `QrService.obtenerImagenQRBytes` | CP-28 | Cumplido |
| RF-23 | ListarPreciosProductoManejador, ParametrosSolicitud, ProductoServiceJdbc, HistorialPrecioRepository | `ListarPreciosProductoManejador.ejecutar`, `ParametrosSolicitud.enteroPositivo`, `ProductoServiceJdbc.listarHistorialPrecios`, `HistorialPrecioRepository.listar` | CP-29 | Cumplido |
| RF-24 | DespachadorSolicitudes, ManejadorConexionServicio, JsonServicio | `DespachadorSolicitudes.despachar`, `ManejadorConexionServicio.run`, `JsonServicio.deserializarSolicitud`, `JsonServicio.serializarRespuesta` | CP-30, CP-123 | Cumplido |

## Sistema 2 (cliente)

| Requisito | Clase(s) | Método(s) o archivo | Casos de prueba | Estado |
|---|---|---|---|---|
| RF-25 | RegistroVentaController, VentaService, EjecutorAsincrono, RegistroVentaFrame | `RegistroVentaController.cargarListas`, `VentaService.cargarCatalogos`, `EjecutorAsincrono.ejecutar`, `RegistroVentaFrame.mostrarIndicadorCarga` | CP-40, CP-41, CP-42 | Cumplido |
| RF-26 | MercanciaTabla, Modelo, VentaService, FormateadorTexto | `MercanciaTabla.reemplazarUnidades`, `Modelo.reemplazar`, `VentaService.listarInventarioDisponible`, `FormateadorTexto.esEnAlmacen` | CP-43, CP-124, CP-125 | Cumplido |
| RF-27 | MercanciaFiltro, FormateadorTexto | `MercanciaFiltro.crearFiltro`, `FormateadorTexto.normalizar` | CP-44, CP-45, CP-46 | Cumplido |
| RF-28 | VentaFormulario, TiendaDTO, VentaService | `VentaFormulario.actualizarCatalogos`, `TiendaDTO.toString`, `VentaService.listarTiendas` | CP-43, CP-124, CP-125 | Cumplido |
| RF-29 | VentaFormulario, UsuarioDTO, VentaService | `VentaFormulario.actualizarCatalogos`, `UsuarioDTO.toString`, `VentaService.listarUsuarios` | CP-43, CP-124, CP-125 | Cumplido |
| RF-30 | RegistroVentaFrame, RegistroVentaController | `RegistroVentaController.cargarListas`, `RegistroVentaFrame.mostrarIndicadorCarga` | CP-43, CP-125 | Cumplido |
| RF-31 | RegistroVentaController, RegistroVentaFrame, VentaFormulario | `RegistroVentaController.esVentaCompleta`, `RegistroVentaFrame.actualizarHabilitacion`, `VentaFormulario.setRegistrarHabilitado` | CP-47, CP-48, CP-49 | Cumplido |
| RF-32 | RegistroVentaController, VentaService, RegistroVentaFrame, FormateadorTexto | `RegistroVentaController.registrarVenta`, `VentaService.registrarVenta`, `RegistroVentaFrame.mostrarMensajeExito`, `RegistroVentaFrame.limpiarFormulario`, `FormateadorTexto.fecha` | CP-50, CP-51, CP-126 | Cumplido |
| RF-33 | PresentadorErrores, TraductorErrores, OperacionDialog | `PresentadorErrores.informar`, `TraductorErrores.esReintentable`, `OperacionDialog.error` | CP-52, CP-61 | Cumplido |
| RF-34 | ProductoController, VentaService, QrDTO, RegistroVentaFrame, QrPreviewDialog | `ProductoController.consultarQr`, `VentaService.obtenerQr`, `QrDTO.decodificarPng`, `RegistroVentaFrame.mostrarQr` | CP-53, CP-54 | Cumplido |
| RF-35 | QrPreviewDialog | `QrPreviewDialog.guardarComoPng` | CP-55, CP-56, CP-57 | Cumplido |
| RF-36 | ProductoController, VentaService, PrecioHistorialDTO, HistorialPrecioDialog, RegistroVentaFrame | `ProductoController.consultarHistorialPrecios`, `VentaService.obtenerHistorialPrecios`, `RegistroVentaFrame.mostrarHistorialPrecios` | CP-58, CP-127 | Cumplido |
| RF-37 | TraductorErrores, DescripcionError, PresentadorErrores | `TraductorErrores.describir`, `TraductorErrores.traducir`, `PresentadorErrores.informar` | CP-42, CP-52, CP-54, CP-69 | Cumplido |
| RF-38 | PresentadorErrores, TraductorErrores, OperacionDialog, RegistroVentaFrame | `TraductorErrores.esReintentable`, `OperacionDialog.preguntarReintento`, `RegistroVentaFrame.mostrarDialogoReintentar` | CP-42, CP-59, CP-60, CP-61, CP-67 | Cumplido |
| RF-39 | ClienteTCP, ConfiguracionNetwork | `ClienteTCP.enviarSolicitud`, `ClienteTCP.validarCorrelacion`, `ConfiguracionNetwork.desdeEntorno` | CP-40, CP-63, CP-69 | Cumplido |
| RF-40 | ConexionTCP, ConfiguracionNetwork, Main | `ConexionTCP.intercambiar`, `ConfiguracionNetwork.desdeEntorno`, `ConfiguracionNetwork.timeoutInferiorAlRecomendado`, `Main.leerConfiguracionOSalir` | CP-62, CP-63, CP-64 | Cumplido |

## Broker

| Requisito | Clase(s) | Método(s) o archivo | Casos de prueba | Estado |
|---|---|---|---|---|
| RF-41 | AdministradorRegistro, RegistroServicios, Proveedor | `AdministradorRegistro.atender`, `RegistroServicios.registrar`, `Proveedor(String, String, int)` | CP-70, CP-71, CP-72 | Cumplido |
| RF-42 | AdministradorRegistro, RegistroServicios | `AdministradorRegistro.atender`, `RegistroServicios.sustituir` | CP-73 | Cumplido |
| RF-43 | AdministradorRegistro, RegistroServicios | `AdministradorRegistro.atender`, `RegistroServicios.eliminar` | CP-74 | Cumplido |
| RF-44 | RegistroServicios, BrokerServer | `RegistroServicios.getServicios`, `BrokerServer.getRegistro` | CP-75 | Cumplido |
| RF-45 | Enrutador, ConectorProveedor, RegistroServicios | `Enrutador.enrutar`, `ConectorProveedor.enviar`, `RegistroServicios.buscar` | CP-76, CP-77 | Cumplido |
| RF-46 | ManejadorConexion | `ManejadorConexion.run` | CP-78, CP-79 | Cumplido |
| RF-47 | ManejadorConexion, JsonBroker, Enrutador, AdministradorRegistro | `ManejadorConexion.run`, `ManejadorConexion.atenderSolicitud`, `JsonBroker.deserializarSolicitud`, `Enrutador.enrutar`, `AdministradorRegistro.atender` | CP-72, CP-79, CP-80 | Cumplido |
| RF-48 | Enrutador, RegistroServicios | `Enrutador.enrutar`, `RegistroServicios.buscar` | CP-81 | Cumplido |
| RF-49 | AdministradorRegistro | `AdministradorRegistro.atender` | CP-82 | Cumplido |
| RF-50 | ConectorProveedor, ConfiguracionBroker | `ConectorProveedor.enviar`, `ConfiguracionBroker.desdeEntorno` | CP-84 | Cumplido |
| RF-51 | PoliticaReintentos, Enrutador, ConectorProveedor | `PoliticaReintentos.ejecutar`, `PoliticaReintentos.intentosTotales`, `Enrutador.enrutar`, `ConectorProveedor.enviar` | CP-77, CP-85, CP-86 | Cumplido |
| RF-52 | RegistroServicios, Enrutador | `RegistroServicios.estaDisponible`, `RegistroServicios.marcarFallo`, `RegistroServicios.marcarExito`, `RegistroServicios.fallos`, `Enrutador.enrutar` | CP-87, CP-88 | Cumplido |
| RF-53 | ManejadorConexion, Enrutador | `ManejadorConexion.run`, `Enrutador.enrutar` | CP-83 | Cumplido |
| RF-54 | BrokerServer, ConfiguracionBroker | `BrokerServer.iniciar`, `ConfiguracionBroker.desdeEntorno` | CP-89 | Cumplido |
| RF-55 | BitacoraBroker | `BitacoraBroker.registrarSolicitud` | CP-90 | Cumplido |
| RF-56 | BitacoraBroker, AdministradorRegistro, Enrutador | `BitacoraBroker.registrarIntentoFallido`, `BitacoraBroker.registrarCambioRegistro`, `BitacoraBroker.registrarNoDisponible` | CP-91 | Cumplido |
| RF-57 | ConfiguracionBroker, Main | `ConfiguracionBroker.desdeEntorno`, `ConfiguracionBroker.desdeMapa`, `Main.main` | CP-92 | Cumplido |
| RF-58 | BrokerServer, Main | `BrokerServer.detener`, `Main.main` (gancho de apagado) | CP-93 | Cumplido |

## Requisitos no funcionales

| Requisito | Clase(s) | Método(s) o archivo | Casos de prueba | Estado |
|---|---|---|---|---|
| RNF-01 | ListarInventarioManejador, MercanciaRepository | `ListarInventarioManejador.ejecutar`, `MercanciaRepository.listar` | CP-31 | Cumplido |
| RNF-02 | ServidorServicio, ConfiguracionServicio (Sistema 1); BrokerServer, ConfiguracionBroker (Broker) | `ServidorServicio.iniciar`, `BrokerServer.iniciar`; archivo `docker-compose.yml` (`SERVICE_POOL_SIZE`, `BROKER_POOL_SIZE`) | CP-100, CP-101 | Cumplido |
| RNF-03 | Enrutador, ConectorProveedor | `Enrutador.enrutar`, `ConectorProveedor.enviar` | CP-94 | Cumplido |
| RNF-04 | Enrutador, ConectorProveedor | `Enrutador.enrutar`, `ConectorProveedor.enviar` | CP-95 | Cumplido |
| RNF-05 | ConexionTCP, ConfiguracionNetwork (Sistema 2) | `ConexionTCP.intercambiar`, `ConfiguracionNetwork.desdeEntorno` | CP-62, CP-64 | Cumplido |
| RNF-06 | RegistroVentaController, VentaService (Sistema 2) | `RegistroVentaController.cargarListas`, `VentaService.cargarCatalogos` | CP-65 | Cumplido |
| RNF-07 | MercanciaFiltro, MercanciaTabla (Sistema 2) | `MercanciaFiltro.crearFiltro`, `MercanciaTabla.reemplazarUnidades` | CP-65 | Cumplido |
| RNF-08 | TareaAsync, UiLauncher (Sistema 1); EjecutorAsincrono (Sistema 2) | `TareaAsync.ejecutar`, `UiLauncher.iniciar`, `EjecutorAsincrono.ejecutar` | CP-32, CP-66 | Cumplido |
| RNF-09 | RegistradorBroker (Sistema 1); Enrutador (Broker); ClienteTCP, ConexionTCP (Sistema 2) | `RegistradorBroker.registrarConReintentos`, `Enrutador.enrutar`, `ClienteTCP.enviarSolicitud`, `ConexionTCP.intercambiar` | CP-102, CP-103 | Cumplido |
| RNF-10 | Paquetes `model`, `network`, `registry`, `routing` y `util` del Broker | Módulo `broker`; archivo `broker/pom.xml` | CP-96 | Cumplido |
| RNF-11 | Solicitud, Respuesta, CodigoError, Servicios, Operaciones, GsonFactory (Common) | Módulo `common` | CP-104, CP-105 | Cumplido |
| RNF-12 | TareaAsync (Sistema 1); EjecutorAsincrono (Sistema 2) | `TareaAsync.ejecutar`, `EjecutorAsincrono.ejecutar`; paquetes `model`, `controller`, `view`, `service`, `repository` y `network` | CP-106, CP-107 | Cumplido |
| RNF-13 | ConfiguracionBD, ConfiguracionServicio (Sistema 1); ConfiguracionBroker (Broker); ConfiguracionNetwork (Sistema 2) | `ConfiguracionBD.desdeEntorno`, `ConfiguracionServicio.desdeEntorno`, `ConfiguracionBroker.desdeEntorno`, `ConfiguracionNetwork.desdeEntorno`; archivos `.env.example` y `docker-compose.yml` | CP-108, CP-109 | Cumplido |
| RNF-14 | ConexionBD, ConfiguracionBD | `ConexionBD.abrir`; archivo `docker/mariadb/init/01_schema.sql` | CP-33 | Cumplido |
| RNF-15 | VentaRepository, VentaService | `VentaRepository.registrarVenta`, `VentaService.registrarVenta` | CP-34 | Cumplido |
| RNF-16 | Transacciones, ProductoServiceJdbc, MercanciaServiceJdbc, QrUnidades | `Transacciones.escribir`, `ProductoServiceJdbc.guardar`, `MercanciaServiceJdbc.registrar`, `QrUnidades.borrarSilenciosamente` | CP-35 | Cumplido |
| RNF-17 | ServidorServicio, ManejadorConexionServicio | `ServidorServicio(int, int, int, DespachadorSolicitudes)`, `ManejadorConexionServicio.run` | CP-36 | Cumplido |
| RNF-18 | ServidorServicio, DespachadorSolicitudes, Main | `Main.main`, `DespachadorSolicitudes.despachar` | CP-37 | Cumplido |
| RNF-19 | Enrutador, AdministradorRegistro, RegistroServicios | `Enrutador.enrutar`, `AdministradorRegistro.atender`, `RegistroServicios.marcarFallo` | CP-97 | Cumplido |
| RNF-20 | ManejadorConexion, JsonBroker | `ManejadorConexion.run`, `JsonBroker.deserializarSolicitud` | CP-98 | Cumplido |
| RNF-21 | RegistroVentaController, PresentadorErrores (Sistema 2) | `RegistroVentaController.registrarVenta`, `PresentadorErrores.informar` | CP-51, CP-60, CP-67 | Cumplido |
| RNF-22 | RegistradorBroker (Sistema 1); AdministradorRegistro, RegistroServicios (Broker) | `RegistradorBroker.registrarConReintentos`, `AdministradorRegistro.atender`, `RegistroServicios.registrar` | CP-110, CP-111 | Cumplido |
| RNF-23 | Paquete `view` del Sistema 2 | Paquete `mx.uady.inventario.cliente.view` | CP-68 | Cumplido |
| RNF-24 | Todos los módulos | Pruebas de `src/test` de cada módulo; Javadoc de las clases y métodos públicos | CP-112, CP-113 | Cumplido |
| RNF-25 | Todos los módulos | Archivos `README.md`, `docker-compose.yml`, `broker/Dockerfile`, `sistema-centralizado/Dockerfile` y `sistema-cliente/Dockerfile` | CP-114, CP-115 | Cumplido |
| RNF-26 | QrService, MercanciaServiceJdbc | `QrService.generarCodigoQR`, `MercanciaServiceJdbc.registrar` | CP-14 | Cumplido |
| RNF-27 | ConfiguracionBD, ListarInventarioManejador, ObtenerQrManejador, DespachadorSolicitudes | `ConfiguracionBD.desdeEntorno`, `ListarInventarioManejador.ejecutar`, `ObtenerQrManejador.ejecutar`, `DespachadorSolicitudes.despachar` | CP-38 | Cumplido |
| RNF-28 | ConectorProveedor, Enrutador | `ConectorProveedor.enviar`, `Enrutador.enrutar` | CP-99 | Cumplido |
| RNF-29 | Módulo `sistema-cliente` | Archivo `sistema-cliente/pom.xml` | CP-68 | Cumplido |
| RNF-30 | ProductoDialog, ProductoValidator, MercanciaPanel, RegistroMercanciaForm, Mensajes | `ProductoValidator.errores`, `MercanciaPanel.mostrarErrorSerie`, `Mensajes.mostrarError` | CP-03, CP-09, CP-10, CP-14 | Cumplido |
| RNF-31 | BitacoraBroker | `BitacoraBroker.registrarSolicitud` | CP-99 | Cumplido |
| RNF-32 | RegistroVentaFrame, VentaFormulario, MercanciaTabla (Sistema 2) | `RegistroVentaFrame.actualizarHabilitacion`, `VentaFormulario.setAlRegistrar`, `MercanciaTabla.setAlCambiarSeleccion` | CP-50 | Cumplido |
| RNF-33 | TraductorErrores, PresentadorErrores, OperacionDialog (Sistema 2) | `TraductorErrores.traducir`, `PresentadorErrores.informar`, `OperacionDialog.error` | CP-42, CP-46, CP-52, CP-57, CP-64, CP-69 | Cumplido |
| RNF-34 | ConexionBD | Archivo `docker/mariadb/init/02_seed.sql` | CP-33 | Cumplido |
| RNF-35 | No aplica (configuración de Docker) | Archivo `docker-compose.yml` (`depends_on` con `condition: service_healthy` y `healthcheck`) | CP-116, CP-117 | Cumplido |
| RNF-36 | AppContext, QrService | `AppContext.directorioQr`; archivo `docker-compose.yml` (volumen `qr_storage`) | CP-39 | Cumplido |
| RNF-37 | CodigoError (Common); Enrutador, BitacoraBroker (Broker); TraductorErrores (Sistema 2) | `Enrutador.enrutar`, `BitacoraBroker.registrarSolicitud`, `TraductorErrores.traducir` | CP-111, CP-118, CP-119 | Cumplido |

## Nota sobre RF-05

**RF-05 (Cumplido parcialmente):** el historial de precios se obtiene con
`ProductoServiceJdbc.listarHistorialPrecios` y CP-07 verifica su orden y la lista vacía, pero la
interfaz del Sistema 1 no tiene una pantalla donde el administrador lo consulte. Hoy solo está
disponible por la operación remota `listarPreciosProducto` (RF-23).
