## 11. Mensajes del sistema

Los mensajes de error se muestran en una ventana **Error** con un texto en español; el detalle técnico solo se escribe en el registro de la aplicación. Si el mismo error aparece en varias pestañas a la vez, se muestra una sola ventana y cada pestaña lo indica en su línea de estado.

### 11.1 Mensajes de éxito e información

| Mensaje | Ventana o lugar | Cuándo aparece |
| --- | --- | --- |
| «Cargando productos…», «Cargando unidades…», «Cargando unidades disponibles…», «Cargando ventas…» | Línea de estado | Mientras se consultan los datos de la pestaña. |
| «Se registró <serie> (<producto>) en almacén.» | Línea de estado de **Mercancía** | Al registrar una unidad. |
| «Venta registrada: <serie> en <tienda> (<fecha>).» | Línea de estado de **Registrar venta** | Al registrar una venta. |
| «El código QR se guardó correctamente.» | Ventana **Código QR** | Al guardar el PNG. |
| «No hay productos registrados. Usa «Nuevo» para agregar uno.» | Línea de estado de **Productos** | El catálogo está vacío. |
| «No hay unidades registradas.» | Línea de estado de **Mercancía** | No hay unidades. |
| «No hay mercancías disponibles para vender.» | Línea de estado de **Registrar venta** | No hay unidades en almacén. |
| «Todavía no hay ventas registradas.» | Línea de estado de **Historial** | No hay ventas. |

### 11.2 Errores generales

| Qué ve | Causa | Qué hacer |
| --- | --- | --- |
| «No se pudo conectar con la base de datos. Verifica que esté en ejecución e inténtalo de nuevo.» | MariaDB está apagada o no se puede alcanzar. | Encienda MariaDB y pulse **Actualizar**. |
| «No se pudo guardar o leer la información. Inténtalo de nuevo; si persiste, consulta el registro.» | La base de datos rechazó la operación, por ejemplo por una contraseña incorrecta. | Reintente; si persiste, revise el registro y la configuración `DB_*`. |
| «Ocurrió un error inesperado. Consulta el registro para más detalles.» | Falla no prevista. | Revise el registro de la aplicación. |
| «No se pudo leer el código QR: <ruta>» | El PNG no se pudo leer de la carpeta `QR_DIR`. | Verifique los permisos de la carpeta y vuelva a pulsar **Ver QR**. |

### 11.3 Qué operación falló

La línea de estado indica qué carga falló:

| Mensaje | Operación |
| --- | --- |
| «No se pudieron cargar los productos.» | Carga de la pestaña **Productos**. |
| «No se pudieron cargar las unidades.» | Carga de la pestaña **Mercancía**. |
| «No se pudieron cargar los datos de ventas.» | Carga de **Registrar venta** (unidades, tiendas y usuarios). |
| «No se pudo cargar el historial de ventas.» | Carga de **Historial**. |

![Error de conexión con la base de datos](Figura%2017.png)

_Figura 17. Error al cargar los datos sin conexión con la base de datos._

