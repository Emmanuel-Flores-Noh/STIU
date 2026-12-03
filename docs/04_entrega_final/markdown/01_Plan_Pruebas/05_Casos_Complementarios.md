# Casos complementarios de límite y de error

## 1. Alcance

Estos casos completan los tipos de caso (normal, límite y error) de los requisitos funcionales principales que en los planes anteriores solo tenían uno o dos tipos. Usan los identificadores **CP-120 a CP-127**:

* **Sistema 1:** RF-11, RF-13, RF-19, RF-20, RF-21 y RF-24.
* **Sistema 2:** RF-26, RF-28, RF-29, RF-30, RF-32 y RF-36.

Además, **CP-79** del plan del Broker se vinculó también a **RF-46**, porque comprueba que una línea inválida no cierra la conexión y que la siguiente solicitud por la misma conexión se atiende.

En los demás requisitos uno de los tres tipos no aplica, o ya está cubierto por el caso de otro requisito, por eso no se les agregó caso:

| Requisitos | Motivo |
|---|---|
| RF-07, RF-33, RF-37, RF-47, RF-48, RF-53 | El requisito describe un rechazo o un error, así que su caso normal es el caso de error que ya existe. |
| RF-49 | Es el rechazo de una operación desconocida del servicio broker. Las operaciones válidas (caso normal) se prueban en CP-70 a CP-74, de RF-41 a RF-43. |
| RF-18 | Es el rechazo de una venta repetida. La venta normal de una unidad disponible se prueba en CP-22 (RF-17). |
| RF-04, RF-05, RF-09 | La búsqueda y los filtros aceptan cualquier texto, y el historial se abre desde un producto de la tabla, así que no hay entrada inválida. El caso límite (sin resultados o sin cambios) ya existe. |
| RF-30 | Si al actualizar llegan listas vacías, el resultado es el mismo que en CP-124. |
| RF-39, RF-43 | No tienen un valor límite: el Sistema 2 solo se comunica con el Broker, y el servicio que se quiere dar de baja existe o no existe (ambos casos están en CP-74). |
| RF-44, RF-52, RF-54, RF-56, RF-58 | Describen un comportamiento interno del Broker (registro en memoria, marca de no disponible, pool de hilos, bitácora y apagado) sin entradas que puedan ser inválidas. |

## 2. Entorno de ejecución

| Elemento | Valor |
|---|---|
| Versión probada | `fe60fd4` (rama `release/1.0.1`) |
| Fecha de ejecución | 2026-12-02 |
| Sistema operativo | CachyOS Linux (amd64) con escritorio KDE |
| Java / Maven | OpenJDK 21, Maven 3.9 |

## 3. Cómo reproducir la ejecución

```bash
mvn install -DskipTests
mvn test -pl sistema-centralizado,sistema-cliente,broker -Dsurefire.failIfNoSpecifiedTests=false \
  -Dtest='MercanciaServiceMemoriaTest,QrServiceTest,ListarTiendasManejadorTest,ListarUsuariosManejadorTest,ListarInventarioManejadorTest,VentaPanelTest,VentaServiceTest,DespachadorSolicitudesTest,VentaFormularioComponentTest,MercanciaTablaComponentTest,FormateadorTextoTest,RegistroVentaControllerTest,ProductoControllerTest,HistorialPrecioTest,ManejadorConexionTest'
```

La sección 5 indica el método exacto que ejecuta cada caso.

## 4. Casos de prueba

| ID | Requisito | Precondición | Entrada | Resultado esperado | Resultado obtenido | Estado | Fecha | Versión |
|---|---|---|---|---|---|---|---|---|
| CP-120 | RF-11 | Sistema 1 con unidades registradas | **Error:** pedir el QR de la unidad inexistente `NO-EXISTE`; leer el QR con ruta nula, en blanco o de un archivo que no existe | La unidad inexistente se rechaza como error de negocio; la ruta nula o en blanco se rechaza y el archivo inexistente produce un error de archivo no encontrado | La unidad inexistente lanzó `NegocioException`; la ruta nula y la ruta en blanco lanzaron `IllegalArgumentException` y el archivo inexistente lanzó `NoSuchFileException` | Aprobado | 2026-12-02 | `fe60fd4` |
| CP-121 | RF-13 | Pestaña Ventas del Sistema 1 | **Límite:** catálogo de tiendas vacío; unidad cargada sin tienda o sin usuario elegidos. **Error:** vender con una unidad, una tienda o un usuario que no existen | Límite: `listarTiendas` devuelve un arreglo vacío y el botón **Registrar venta** sigue deshabilitado hasta tener unidad, tienda y usuario. Error: la venta se rechaza con el mensaje de la causa | El arreglo llegó vacío; el botón se habilitó solo al tener unidad, tienda y usuario. Las ventas se rechazaron con «La mercancía no existe», «La tienda no existe» y «El usuario no existe» | Aprobado | 2026-12-02 | `fe60fd4` |
| CP-122 | RF-19, RF-20, RF-21 | Sistema 1 con la consulta a la base de datos fallando | **Error:** `listarTiendas`, `listarUsuarios` y `listarInventario` cuando la consulta lanza una excepción | La excepción llega al despachador, que responde `ERROR_INTERNO` sin cerrar el servidor | Las tres operaciones propagaron la excepción y el despachador la convirtió en `ERROR_INTERNO` | Aprobado | 2026-12-02 | `fe60fd4` |
| CP-123 | RF-24 | Sistema 1 con `inventario.listarInventario` registrado | **Límite:** solicitud válida con `parametros` nulo | El manejador recibe un objeto vacío y la respuesta es `EXITO` | El manejador recibió un objeto vacío y la respuesta fue `EXITO` | Aprobado | 2026-12-02 | `fe60fd4` |
| CP-124 | RF-26, RF-28, RF-29 | Sistema 2 abierto | **Límite:** el Sistema 1 devuelve inventario, tiendas y usuarios vacíos (o nulos) | La tabla queda con 0 filas sin errores y las listas de tienda y usuario quedan sin selección | La tabla quedó con 0 filas con lista vacía y con lista nula; las listas quedaron sin tienda ni usuario seleccionados | Aprobado | 2026-12-02 | `fe60fd4` |
| CP-125 | RF-26, RF-28, RF-29, RF-30 | Sistema 2 abierto | **Error:** (a) unidades con estado `VENDIDO`, `BAJA`, vacío o nulo; (b) cargar o actualizar las listas sin conexión con el Broker | (a) Ninguna de esas unidades se considera «En almacén». (b) La barra de estado muestra el error de carga y se ofrece reintentar | (a) Las cuatro se rechazaron como no disponibles. (b) Se mostró el mensaje de error de listas y se ofreció reintentar | Aprobado | 2026-12-02 | `fe60fd4` |
| CP-126 | RF-32 | Sistema 2 con tienda y usuario elegidos | **Error:** registrar la venta sin unidad seleccionada | No se envía la solicitud y se muestra el aviso de datos incompletos | No se invocó el servicio de ventas y se mostró el mensaje de datos incompletos | Aprobado | 2026-12-02 | `fe60fd4` |
| CP-127 | RF-36 | Sistema 2 con una unidad seleccionada | **Error:** (a) consultar el historial de precios con la conexión perdida; (b) recibir un historial con todos sus datos nulos | (a) No se muestra el historial y se ofrece reintentar. (b) El diálogo se abre sin lanzar excepciones | (a) No se mostró el historial y se ofreció reintentar. (b) El diálogo se creó y se cerró sin excepciones | Aprobado | 2026-12-02 | `fe60fd4` |

## 5. Evidencia por caso

| Caso | Pruebas automatizadas que lo ejecutan |
|---|---|
| CP-120 | `MercanciaServiceMemoriaTest` (`asegurarQrDeUnaUnidadInexistenteEsErrorDeNegocio`), `QrServiceTest` (`leerElQrExigeUnaRutaYFallaSiElArchivoNoExiste`) |
| CP-121 | `ListarTiendasManejadorTest` (`catalogoSinTiendas_devuelveArregloVacio`), `VentaPanelTest` (`noPermiteVenderSinMercanciaOTiendaOUsuario`), `VentaServiceTest` (`rechazaVenderUnaUnidadTiendaOUsuarioInexistentes`) |
| CP-122 | `ListarTiendasManejadorTest`, `ListarUsuariosManejadorTest` y `ListarInventarioManejadorTest` (`servicioFalla_propagaLaExcepcion`), `DespachadorSolicitudesTest` (`excepcionDelManejadorSeConvierteEnErrorInterno`) |
| CP-123 | `DespachadorSolicitudesTest` (`parametrosNulosLleganAlManejadorComoObjetoVacio`) |
| CP-124 | `MercanciaTablaComponentTest` (`modelo_CasoLimite_ListaVaciaONula`), `VentaFormularioComponentTest` (`ventaFormulario_CasoLimite_CatalogosVacios`) |
| CP-125 | `FormateadorTextoTest` (`esEnAlmacen_CasoError_RechazaOtrosEstados`), `RegistroVentaControllerTest` (`cargarListas_CasoError_FalloAlCargar`) |
| CP-126 | `RegistroVentaControllerTest` (`registrarVenta_CasoError_DatosIncompletosRechazaEnvio`) |
| CP-127 | `ProductoControllerTest` (`consultarHistorialPrecios_CasoError_FalloRedInformaError`), `HistorialPrecioTest` (`historialPrecios_CasoError_DatosNulosOMalformados`) |
| CP-79 (RF-46) | `ManejadorConexionTest` (`jsonMalformadoRespondeParametrosInvalidosYLaConexionSigueAtendiendo`), ejecutado de nuevo el 2026-12-02 sobre `fe60fd4` |

## 6. Resumen

| Concepto | Valor |
|---|---|
| Casos nuevos | 8 (CP-120 a CP-127) |
| Pruebas automatizadas ejecutadas | 18, todas aprobadas |
| Aprobados | 8 de 8 en la primera ejecución |
| Defectos encontrados | Ninguno |
