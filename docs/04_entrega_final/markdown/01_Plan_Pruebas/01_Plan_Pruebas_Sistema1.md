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

# Plan de pruebas de caja negra del Sistema 1

## 1. Alcance

Este plan verifica el Sistema 1 (Sistema Centralizado / Proveedor, módulo `sistema-centralizado`)
contra los requisitos del ERS:

* **Funcionales:** RF-01 a RF-24.
* **No funcionales:** RNF-01, RNF-08, RNF-14 a RNF-18, RNF-26, RNF-27, RNF-30, RNF-34 y RNF-36.

Los casos usan los identificadores **CP-01 a CP-39**. Cada caso indica si prueba un valor normal,
un valor límite o un error. RNF-26 y RNF-30 se verifican dentro de los casos de captura
(CP-03, CP-09 y CP-14) y se indican en la columna Requisito.

## 2. Entorno de ejecución

| Elemento | Valor |
|---|---|
| Versión probada | 1.0.0-SNAPSHOT, commit `b15f711` (rama `dev/chris`) |
| Fecha de ejecución | 2026-11-30 |
| Sistema operativo | Windows 11 Pro |
| Java | JDK 26.0.2.1 (código compilado para Java 21) |
| Maven | 3.10.0 |
| Base de datos | MariaDB 11.4 en Docker, inicializada con `docker/mariadb/init` |
| Docker | Engine 29.9.1, Testcontainers 2.0.5 |

## 3. Cómo reproducir la ejecución

Cada caso se ejecuta con pruebas automatizadas de JUnit 5 que tratan al sistema como caja negra:
dan una entrada por la interfaz, por el servicio o por el socket TCP, y comparan la salida con lo
que pide el ERS. La sección 5 indica qué prueba ejecuta cada caso.

| Comando | Qué ejecuta | Requiere |
|---|---|---|
| `mvn test` | Pruebas sin base de datos (interfaz, servicios en memoria, red) | JDK 21 o superior y pantalla para las pruebas de Swing |
| `mvn -Pintegracion test` | Pruebas con `@Tag("mariadb")` contra MariaDB real | MariaDB con el esquema y los datos iniciales, y las variables `DB_*` |
| `mvn -Pdocker test` | Prueba con `@Tag("docker")` que levanta la pila con Docker | Docker en ejecución |

## 4. Casos de prueba

| ID | Requisito | Precondición | Entrada | Resultado esperado | Resultado obtenido | Estado | Fecha | Versión |
|---|---|---|---|---|---|---|---|---|
| CP-01 | RF-01 | Catálogo de productos cargado | **Normal:** nombre «  Monitor  » (con espacios alrededor), descripción de solo espacios | El producto se guarda con id asignado, nombre sin espacios, descripción nula y 0 unidades | Se guardó con id asignado, nombre «Monitor», descripción nula y 0 unidades | Aprobado | 2026-11-30 | `b15f711` |
| CP-02 | RF-01, RF-02 | Formulario de producto abierto | **Límite:** nombre de 150 caracteres (también con espacios alrededor); precios 0.01 y 99,999,999.99 | Se aceptan y se guardan; el nombre se guarda sin los espacios | Los tres valores se aceptaron y se guardaron; el nombre quedó sin espacios | Aprobado | 2026-11-30 | `b15f711` |
| CP-03 | RF-01, RF-02, RNF-30 | Formulario de producto abierto | **Error:** nombre vacío; nombre de 151 caracteres; precio 0; precio 0.001; precio 100,000,000; precio «abc» | No se guarda nada y el mensaje en español aparece debajo del campo con error, indicando el valor esperado | No se guardó nada. Mensajes bajo el campo: «El nombre es obligatorio.», «El nombre admite como máximo 150 caracteres.», «El precio debe ser mayor que 0.», «El precio admite como máximo 2 decimales.», «El precio no puede ser mayor que 99999999.99.», «Escribe un precio válido, por ejemplo 1250.50.» | Aprobado | 2026-11-30 | `b15f711` |
| CP-04 | RF-02 | Producto existente seleccionado | **Normal:** editar nombre y descripción. **Error:** editar un producto borrado de la base de datos | Normal: el producto se actualiza. Error: «El producto ya no existe; actualiza la lista e inténtalo de nuevo.» y no se guarda nada | Normal: se actualizó. Error: se mostró el mensaje esperado y no hubo cambios | Aprobado | 2026-11-30 | `b15f711` |
| CP-05 | RF-03 | Producto 3 del seed, «Silla ergonomica», con precio 3499.00 | **Normal:** cambiar el precio. **Límite:** mismo precio con otra escala (3499.0000 y 3499); cambiar solo la descripción. **Error:** forzar un fallo al actualizar | Un registro con el precio anterior solo si el precio cambia; si la actualización falla, no queda historial | Se creó un registro solo al cambiar el precio; con el mismo precio o solo la descripción no hubo registro; con el fallo forzado no quedó historial ni cambio | Aprobado | 2026-11-30 | `b15f711` |
| CP-06 | RF-04 | Tabla con «Silla ergonómica», «Silla de visita» y «Laptop Lenovo» | **Normal:** «ergonomica», «silla». **Límite:** búsqueda vacía | Coincidencias parciales sin distinguir mayúsculas ni acentos; vacía muestra todo | «ergonomica» encontró «Silla ergonómica»; «silla» encontró las dos sillas; la búsqueda vacía mostró los tres | Aprobado | 2026-11-30 | `b15f711` |
| CP-07 | RF-05 | Producto con precio 100.00 que cambia a 200.00, 300.00 y 400.00; otro producto sin cambios | **Normal:** consultar el historial. **Límite:** producto que nunca cambió | Precios anteriores del más antiguo al más reciente; lista vacía si no hay cambios | Historial 100.00, 200.00, 300.00 en orden de fecha; lista vacía para el producto sin cambios | Aprobado | 2026-11-30 | `b15f711` |
| CP-08 | RF-06, RF-08 | Producto existente | **Normal:** serie «PRUEBA-A». **Límite:** serie de 100 caracteres con espacios alrededor | La unidad aparece «En almacén» con su QR generado; la serie se guarda sin espacios | Se registró «En almacén» con su PNG y su ruta; la serie de 100 caracteres se guardó recortada | Aprobado | 2026-11-30 | `b15f711` |
| CP-09 | RF-06, RNF-30 | Pantalla de Mercancía | **Error:** serie vacía o solo espacios; serie de 101 caracteres; producto inexistente | No se registra nada y el mensaje se muestra junto al campo de serie | No se registró. Mensajes: «El número de serie es obligatorio.», «El número de serie admite como máximo 100 caracteres.» y «El producto seleccionado ya no existe; actualiza la lista.»; el campo se resaltó | Aprobado | 2026-11-30 | `b15f711` |
| CP-10 | RF-07, RNF-30 | Existe la unidad SN-UADY-0001 | **Error:** registrar «sn-uady-0001» | Mensaje «Ya existe una unidad con el número de serie ‘sn-uady-0001’.» junto al campo; no se crea la unidad | 1.ª ejecución: se rechazó junto al campo, pero con comillas rectas («…serie "sn-uady-0001".»), ver 6.2. 2.ª ejecución: se rechazó con el mensaje exacto y no se creó la unidad | Aprobado tras corrección | 2026-11-30 | `b15f711` |
| CP-11 | RF-08 | Unidad nueva | **Normal:** registrar y luego vender. **Error:** registrar de nuevo como En almacén una unidad vendida | Inicia «En almacén»; pasa a «Vendido» al venderse; no regresa a «En almacén» | Inició «En almacén», pasó a «Vendido» y el reintento se rechazó sin cambiar el estado | Aprobado | 2026-11-30 | `b15f711` |
| CP-12 | RF-09 | Unidades del seed cargadas | **Normal:** filtrar por producto, por estado y por serie parcial sin acentos. **Límite:** filtros sin resultados; sin unidades | Tabla con Número de serie, Producto, Estado y QR; «No hay unidades con los filtros elegidos.» o «No hay unidades registradas.» | Se filtró correctamente por cada criterio y se mostraron ambos mensajes en los casos vacíos | Aprobado | 2026-11-30 | `b15f711` |
| CP-13 | RF-10 | Directorio de QR vacío | **Normal:** serie SN-001, producto 7 «Producto ágil». **Límite:** id de producto 1 | PNG de 300 × 300 llamado SN-001.png con el texto «ID: 7 \| Producto: Producto ágil \| SN: SN-001» en UTF-8 | Se generó SN-001.png de 300 × 300; al decodificarlo se obtuvo el texto exacto, con el acento correcto | Aprobado | 2026-11-30 | `b15f711` |
| CP-14 | RF-10, RNF-26, RNF-30 | Directorio de QR vacío | **Error:** serie «../x» (y «../fuera») | Se rechaza; no se crea ningún archivo dentro ni fuera del directorio y no se guarda la unidad | Rechazada con «El número de serie contiene una ruta no válida.»; ningún archivo creado y 0 unidades en la base de datos | Aprobado | 2026-11-30 | `b15f711` |
| CP-15 | RF-11 | Unidad sin PNG y otra con PNG | **Normal:** «Ver QR» de la unidad sin PNG. **Límite:** «Ver QR» de una unidad con PNG; PNG borrado | Si falta el PNG se genera antes de mostrarlo; si existe no se regenera | Se generó el PNG faltante y se mostró; el existente no se regeneró; el borrado se volvió a generar | Aprobado | 2026-11-30 | `b15f711` |
| CP-16 | RF-12 | Vista previa del QR abierta | **Normal:** guardar en una ruta. **Límite:** cancelar el diálogo; sobrescribir un archivo. **Error:** carpeta destino inexistente | Copia en la ruta y «El código QR se guardó correctamente.»; cancelar no crea archivo; error «No se pudo guardar el código QR: <causa>» | Copia idéntica con el mensaje de éxito; al cancelar no se creó archivo; el error mostró el mensaje con su causa | Aprobado | 2026-11-30 | `b15f711` |
| CP-17 | RF-13 | Base de datos con datos iniciales | **Normal:** abrir la pestaña Ventas | Listas de tiendas y usuarios del seed, ordenadas por nombre; sin pantallas de alta, edición o borrado | Se cargaron las 3 tiendas y los usuarios del seed en orden; no existen pantallas de mantenimiento | Aprobado | 2026-11-30 | `b15f711` |
| CP-18 | RF-14 | Ventas registradas en varias fechas | **Normal:** filtrar por tienda, producto y serie. **Límite:** rango con ventas a las 00:00 y a las 23:59 de los extremos; «Desde» posterior a «Hasta» | Tabla ID, Número de serie, Producto, Tienda, Usuario y Fecha de la más reciente a la más antigua; rango inclusivo; rango invertido sin resultados | Cada filtro funcionó solo y combinado; el rango incluyó ambos extremos; el rango invertido no mostró ventas | Aprobado | 2026-11-30 | `b15f711` |
| CP-19 | RF-14 | Historial cargado | **Error:** fecha «2026-13-01» en «Desde» | La fecha se ignora, los demás filtros siguen aplicando y la barra muestra «Las fechas deben escribirse como aaaa-mm-dd, por ejemplo 2026-11-12.» | La fecha se ignoró, los demás filtros siguieron aplicando y se mostró el mensaje exacto | Aprobado | 2026-11-30 | `b15f711` |
| CP-20 | RF-15 | Unidad SN-UADY-0001 en almacén | **Normal:** vender con tienda y usuario y confirmar. **Límite:** cancelar la confirmación. **Error:** sin unidad, tienda o usuario | Pasa a «Vendido» y aparece en el historial; cancelar no vende; sin datos no se puede vender | Se vendió y las demás pestañas se actualizaron; al cancelar no se vendió; sin datos el botón quedó deshabilitado | Aprobado | 2026-11-30 | `b15f711` |
| CP-21 | RF-16 | Broker simulado | **Normal:** el Broker acepta. **Límite:** rechaza dos veces y acepta la tercera. **Error:** el Broker no escucha | Registra gestorTiendas, inventario y gestorPrecios con su host y puerto; reintenta; al agotar los intentos se rinde y el servicio sigue escuchando | Registró los tres servicios; acertó al tercer intento; con el Broker caído se rindió sin bloquear el arranque | Aprobado | 2026-11-30 | `b15f711` |
| CP-22 | RF-17 | Unidad en almacén, tienda 1 y usuario 2 | **Normal:** `actualizarTiendaVenta` por TCP. **Límite:** id_tienda e id_usuario iguales a 1 | Respuesta {numero_serie, id_tienda, fecha_venta} con el mismo idSolicitud | Respondió con los tres campos y conservó el idSolicitud; los ids 1 se aceptaron | Aprobado | 2026-11-30 | `b15f711` |
| CP-23 | RF-17 | Unidad en almacén | **Error:** sin numero_serie; id_tienda 0, -5, «abc», **1.5** y **4294967297**; tienda, usuario o unidad inexistentes | PARAMETROS_INVALIDOS y no se registra la venta | 1.ª ejecución: 1.5 y 4294967297 se aceptaron como tienda 1 (defecto, ver 6.1). 2.ª ejecución: todos se rechazaron y no se registró la venta | Aprobado tras corrección | 2026-11-30 | `b15f711` |
| CP-24 | RF-18 | Unidad en almacén | **Error:** segunda venta de la misma unidad; 10 ventas simultáneas | Solo una se registra; las demás reciben PARAMETROS_INVALIDOS «La mercancía ya fue vendida» | Se registró una sola venta; las demás recibieron el mensaje esperado | Aprobado | 2026-11-30 | `b15f711` |
| CP-25 | RF-19 | Catálogo de tiendas | **Normal:** `listarTiendas`. **Límite:** catálogo vacío | Arreglo de tiendas con id, nombre y dirección ordenado por nombre; arreglo vacío si no hay | Devolvió los tres campos en orden; con el catálogo vacío devolvió [] | Aprobado | 2026-11-30 | `b15f711` |
| CP-26 | RF-20 | Usuarios con varios roles | **Normal:** `listarUsuarios`. **Límite:** ningún usuario con rol Proveedor | Solo usuarios «Proveedor Sistema 2», con id, rol, nombres y apellidos; arreglo vacío si no hay | Excluyó al administrador y devolvió solo proveedores; sin proveedores devolvió [] | Aprobado | 2026-11-30 | `b15f711` |
| CP-27 | RF-21 | Unidades en almacén y vendidas | **Normal:** `listarInventario`. **Límite:** todas vendidas | Solo unidades «En almacén» con {numeroSerie, idProducto, nombreProducto, estado}, sin la ruta del QR | Devolvió solo las unidades en almacén con los cuatro campos y sin ruta; con todas vendidas devolvió [] | Aprobado | 2026-11-30 | `b15f711` |
| CP-28 | RF-22 | Unidad existente | **Normal:** `obtenerQr`. **Límite:** unidad sin PNG. **Error:** unidad inexistente; numero_serie ausente o vacío | {numeroSerie, idProducto, nombreProducto, pngBase64}; si falta el PNG se genera; error PARAMETROS_INVALIDOS | Devolvió los cuatro campos; generó el PNG faltante; los errores respondieron PARAMETROS_INVALIDOS | Aprobado | 2026-11-30 | `b15f711` |
| CP-29 | RF-23 | Producto con un cambio de precio | **Normal:** `listarPreciosProducto` del producto. **Límite:** id 1 sin cambios. **Error:** id 0, ausente, «abc», 999 | {idProducto, nombre, precioActual, historial}; historial vacío; PARAMETROS_INVALIDOS con «El producto 999 no existe» | Devolvió el precio actual y el anterior; historial vacío para el id 1; todos los errores fueron PARAMETROS_INVALIDOS con el mensaje esperado | Aprobado | 2026-11-30 | `b15f711` |
| CP-30 | RF-24 | Servidor TCP activo | **Error:** servicio desconocido; operación desconocida; operación sin manejador; JSON malformado; excepción del manejador. **Normal:** varias solicitudes en la misma conexión | SERVICIO_DESCONOCIDO, OPERACION_NO_SOPORTADA, PARAMETROS_INVALIDOS o ERROR_INTERNO con el mismo idSolicitud, sin cerrar la conexión | Cada caso devolvió su código, conservó el idSolicitud y la conexión siguió atendiendo | Aprobado | 2026-11-30 | `b15f711` |
| CP-31 | RNF-01 | MariaDB con 1,000 unidades en almacén | 10 llamadas a `listarInventario` por TCP | Cada una en menos de 2 s | 62, 17, 16, 15, 16, 14, 13, 12, 14 y 13 ms | Aprobado | 2026-11-30 | `b15f711` |
| CP-32 | RNF-08 | Ventana principal con un retraso de 3 s en los datos | Cambiar tres veces de pestaña mientras la carga está en curso | Cada cambio responde en menos de 200 ms y la carga termina en segundo plano | Los tres cambios respondieron en menos de 200 ms; la tabla seguía vacía durante los cambios y se llenó al terminar | Aprobado | 2026-11-30 | `b15f711` |
| CP-33 | RNF-14, RNF-34 | MariaDB inicializada con `01_schema.sql` y `02_seed.sql` | Consultar las tablas de la base de datos y contar sus filas | Exactamente las 7 tablas del esquema; roles, usuarios y tiendas cargados | Tablas: historial_precio, mercancia, productos, roles, tiendas_almacenes, usuarios y ventas. Datos: 3 roles, 4 usuarios, 3 tiendas, 5 productos y 10 unidades | Aprobado | 2026-11-30 | `b15f711` |
| CP-34 | RNF-15 | MariaDB con una unidad en almacén | 10 hilos venden la misma unidad al mismo tiempo | En la base de datos queda 1 venta y los otros 9 hilos reciben PARAMETROS_INVALIDOS | 1 venta registrada y 9 rechazos con «La mercancía ya fue vendida» | Aprobado | 2026-11-30 | `b15f711` |
| CP-35 | RNF-16 | MariaDB y directorio de QR | Forzar un fallo tras el primer paso de: editar producto con cambio de precio; registrar unidad con su QR; registrar unidad cuyo PNG no se puede escribir | La base de datos y el directorio de QR quedan igual que antes | Sin producto editado sin historial, sin unidad sin QR y sin PNG huérfano | Aprobado | 2026-11-30 | `b15f711` |
| CP-36 | RNF-17 | Servidor con el timeout por defecto | Abrir un socket sin enviar datos | El servidor lo cierra entre 5 y 6 s después | Se cerró dentro del intervalo (≈ 5.1 s) | Aprobado | 2026-11-30 | `b15f711` |
| CP-37 | RNF-18 | Servidor arrancado con los servicios JDBC y sin MariaDB | Enviar `listarTiendas` dos veces | ERROR_INTERNO en ambas, sin terminar el proceso | El servidor arrancó; ambas respuestas fueron ERROR_INTERNO, sin usuario ni contraseña en el mensaje; el servidor siguió activo | Aprobado | 2026-11-30 | `b15f711` |
| CP-38 | RNF-27 | Datos del seed | Ejecutar las seis operaciones remotas y tres solicitudes con error; buscar contraseñas en el código fuente | Ninguna respuesta incluye rutas del sistema de archivos ni credenciales; no hay contraseñas escritas en el código | Ninguna respuesta incluyó la carpeta de QR, nombres de PNG, rutas ni credenciales; no se encontraron contraseñas en `src/main` | Aprobado | 2026-11-30 | `b15f711` |
| CP-39 | RNF-36 | Pila con MariaDB y el Sistema 1 en Docker | Pedir `obtenerQr` de SN-UADY-0001 y reiniciar el contenedor del Sistema 1 | El PNG sigue en el volumen `qr_storage` tras el reinicio | El directorio está montado sobre `qr_storage`; tras el reinicio el PNG conservó su fecha de modificación y se devolvió la misma imagen | Aprobado | 2026-11-30 | `b15f711` |

## 5. Evidencia de cada caso

Todas las pruebas están en `sistema-centralizado/src/test/java/mx/uady/inventario/central/` y
llevan la etiqueta `@Tag` del requisito que verifican.

| ID | Pruebas que lo ejecutan |
|---|---|
| CP-01 | `ProductoServiceJdbcIntegracionTest` (crea un producto normalizado), `ProductoServiceMemoriaTest`, `ProductoValidatorTest` (descripción vacía) |
| CP-02 | `ProductoDialogTest` (acepta los valores límite), `ProductoValidatorTest` (precio mínimo, precio máximo, espacios en el nombre) |
| CP-03 | `ProductoDialogTest` (mensaje junto al campo, textos que no son precios), `ProductoValidatorTest`, `ProductoServiceMemoriaTest` (rechaza datos inválidos) |
| CP-04 | `ProductosPanelTest` (editar), `ProductoServiceJdbcIntegracionTest` y `ProductoServiceMemoriaTest` (producto inexistente) |
| CP-05 | `ProductoServiceJdbcIntegracionTest` (RF-03, RNF-16), `ProductoServiceMemoriaTest` (RF-03) |
| CP-06 | `ProductosPanelTest` (filtra sin acentos), `FiltroTextoTest`, `ProductoServiceMemoriaTest` |
| CP-07 | `ProductoServiceJdbcIntegracionTest` (RF-05) |
| CP-08 | `MercanciaServiceJdbcIntegracionTest` (registra la unidad), `MercanciaValidatorTest` (100 caracteres), `MercanciaControllerTest` |
| CP-09 | `MercanciaValidatorTest`, `RegistroMercanciaFormTest`, `MercanciaPanelRegistroYFiltrosTest`, `MercanciaServiceJdbcIntegracionTest` (producto inexistente) |
| CP-10 | `MercanciaControllerTest` (serie duplicada junto al campo), `MercanciaServiceJdbcIntegracionTest` y `MercanciaServiceMemoriaTest` (RF-07), `MercanciaRepositoryTest` |
| CP-11 | `EstadoMercanciaReglasTest`, `VentasMemoriaTest` |
| CP-12 | `MercanciaPanelTest`, `FiltrosMercanciaBarTest`, `ResumenPanelesTest`, `MercanciaServiceJdbcIntegracionTest` (filtros), `TablaFiltrableTest` |
| CP-13 | `QrServiceTest` (payload, 300 × 300, identificador mínimo) |
| CP-14 | `QrServiceTest` y `MercanciaServiceJdbcIntegracionTest` (serie ../x), `MercanciaServiceMemoriaTest` (RNF-26) |
| CP-15 | `MercanciaControllerTest` (Ver QR), `MercanciaServiceMemoriaTest` y `MercanciaServiceJdbcIntegracionTest` (asegurar QR) |
| CP-16 | `QrExportadorTest` |
| CP-17 | `ConsultasVentaJdbcIntegracionTest` y `VentasMemoriaTest` (catálogos), `VentaControllerTest`, `CombosPanelesTest` |
| CP-18 | `VentaHistorialFiltrosTest`, `CriteriosHistorialVentasTest`, `VentaHistorialPanelTest`, `ConsultasVentaJdbcIntegracionTest` |
| CP-19 | `VentaHistorialFiltrosTest` y `CriteriosHistorialVentasTest` (fecha mal escrita), `ResumenPanelesTest` |
| CP-20 | `VentaControllerTest`, `VentaPanelTest` |
| CP-21 | `RegistradorBrokerTest` |
| CP-22 | `ActualizarTiendaVentaManejadorTest`, `VentaServicioTcpTest`, `VentaServiceTest` |
| CP-23 | `VentaServiceTest` (identificador con decimales o fuera de rango, parámetros inválidos, inexistentes), `ParametrosSolicitudTest`, `ActualizarTiendaVentaManejadorTest` |
| CP-24 | `VentaServiceTest` (RF-18), `ActualizarTiendaVentaManejadorTest` (RF-18), `VentaRepositoryIntegracionTest` |
| CP-25 | `ListarTiendasManejadorTest` |
| CP-26 | `ListarUsuariosManejadorTest` |
| CP-27 | `ListarInventarioManejadorTest` |
| CP-28 | `ObtenerQrManejadorTest`, `ParametrosSolicitudTest` |
| CP-29 | `ListarPreciosProductoManejadorTest`, `ParametrosSolicitudTest` |
| CP-30 | `DespachadorSolicitudesTest`, `ServidorServicioTest`, `JsonServicioTest` |
| CP-31 | `ListarInventarioRendimientoIntegracionTest` |
| CP-32 | `UiLauncherRespuestaTest`, `TareaAsyncTest` |
| CP-33 | `ConexionBDIntegracionTest` |
| CP-34 | `VentaRepositoryIntegracionTest`, `VentaServiceTest` (diez ventas simultáneas) |
| CP-35 | `ProductoServiceJdbcIntegracionTest` y `MercanciaServiceJdbcIntegracionTest` (RNF-16), `MercanciaServiceMemoriaTest` (RNF-16), `TransaccionesTest` |
| CP-36 | `ServidorServicioTest` (RNF-17) |
| CP-37 | `ServicioSinBaseDeDatosTest` |
| CP-38 | `RespuestasSinDatosSensiblesTest`, `ListarInventarioManejadorTest` (RNF-27), `ConfiguracionBDTest` |
| CP-39 | `QrStoragePersistenciaDockerTest`, `DockerComposeQrStorageTest` |

## 6. Defectos y observaciones

### 6.1 CP-23: identificadores con decimales o fuera de rango

| Ejecución | Versión | Resultado |
|---|---|---|
| 1.ª (2026-11-30) | `e3f95d3` | **Fallido.** `id_tienda` 1.5 se aceptó como 1 y 4294967297 (2³² + 1) también se convirtió en 1: la venta se registraba en la tienda 1. El mismo defecto afectaba a `id_producto` de `listarPreciosProducto`. |
| 2.ª (2026-11-30) | `a227d93` | **Aprobado.** Ambos valores se rechazan con PARAMETROS_INVALIDOS («El parámetro id_tienda debe ser un entero») y no se registra la venta. |
| Final (2026-11-30) | `b15f711` | **Aprobado.** Sin cambios respecto a la 2.ª ejecución. |

* **Causa:** `JsonElement.getAsInt()` de Gson trunca los decimales y no detecta el desbordamiento.
* **Corrección:** commit `a227d93`. `VentaService` y `ParametrosSolicitud` leen el valor con
  `getAsBigDecimal().intValueExact()`, que rechaza ambos casos.
* **Impacto:** el Sistema 2 siempre envía enteros, por lo que no ocurría en el uso normal, pero
  una solicitud malformada podía registrar una venta en una tienda equivocada sin aviso.

### 6.2 CP-10: comillas del mensaje de serie duplicada

| Ejecución | Versión | Resultado |
|---|---|---|
| 1.ª (2026-11-30) | `a227d93` | **Con observación.** La unidad se rechazó y el mensaje apareció junto al campo, pero con comillas rectas dobles: «Ya existe una unidad con el número de serie "sn-uady-0001".». El ERS lo indica con comillas tipográficas simples. |
| 2.ª (2026-11-30) | `b15f711` | **Aprobado.** El mensaje es exactamente «Ya existe una unidad con el número de serie ‘sn-uady-0001’.». |

* **Causa:** `SerieDuplicadaException` armaba el mensaje con `\"` en lugar de `‘` y `’`. Las
  pruebas solo comprobaban que el texto empezara con «Ya existe», por lo que no lo detectaban.
* **Corrección:** commit `b15f711`. Se cambiaron las comillas y las pruebas de
  `MercanciaControllerTest` y `MercanciaServiceMemoriaTest` comparan ahora el mensaje completo.
* **Impacto:** solo de presentación; la regla de RF-07 ya se cumplía.

## 7. Resumen

| Concepto | Valor |
|---|---|
| Casos diseñados | 39 (CP-01 a CP-39) |
| Aprobados en la 1.ª ejecución | 37 |
| Fallidos o con observación en la 1.ª ejecución | 2 (CP-23 fallido y CP-10 con observación), corregidos y aprobados en la 2.ª ejecución |
| Aprobados en la versión final (`b15f711`) | 39 |
| Pruebas automatizadas ejecutadas en la versión final | 281 de `mvn test`, 20 de `mvn -Pintegracion test` y 1 de `mvn -Pdocker test`, todas aprobadas |
