## 10. Mensajes del sistema

La aplicación nunca muestra código técnico (como JSON) ni trazas internas sin explicación. Todos los mensajes de error empiezan con una frase en español que indica qué operación falló, seguida de la causa y, cuando corresponde, la pregunta de reintento.

### 10.1 Mensajes de éxito e información

| Mensaje | Ventana o lugar | Cuándo aparece |
| --- | --- | --- |
| «Cargando...» | Indicador de estado | Mientras se consultan tiendas, usuarios e inventario. |
| «Listo» | Indicador de estado | Cuando terminó la carga y puede trabajar. |
| «Venta registrada con éxito» | Confirmación de venta | Al registrarse una venta. Incluye unidad, producto, tienda y fecha. |
| «Código QR guardado en:» | Confirmación de guardado | Al guardar el QR como PNG. Indica la ruta completa del archivo. |
| «Este producto no ha cambiado de precio.» | Historial de precios | El producto no tiene registros de cambios de precio. |

### 10.2 Errores que ofrecen reintentar

Estas ventanas muestran el motivo del fallo y la pregunta «¿Desea reintentar la operación?» con los botones **Sí** y **No**. La opción marcada por defecto es **No**: la aplicación solo reintenta si usted elige **Sí**.

| Situación / Título | Texto en pantalla | Causa | Qué hacer |
| --- | --- | --- | --- |
| Tiempo de espera agotado (cliente) | «El servidor tardó demasiado en responder. Intente de nuevo en unos momentos.» | El sistema no contestó dentro del tiempo permitido (`CLIENT_TIMEOUT_MS`). | Espere unos instantes y elija **Sí**. |
| Tiempo de espera agotado (Broker) | «El sistema central no respondió a tiempo (error E005): …» | El Broker no obtuvo respuesta del sistema central. | Espere unos instantes y elija **Sí**; si persiste, avise al administrador. |
| Sin conexión con el Broker | «No hay conexión con el servidor central. Verifique que el Broker esté encendido.» | La aplicación no pudo conectarse con el Broker. | Revise la red y avise al administrador si continúa. |
| Conexión interrumpida | «Se perdió la conexión con el Broker antes de recibir la respuesta.» | La conexión se cortó a mitad de la operación. | Si era una venta, siga la sección 6.5 antes de reintentar. |
| Respuesta no válida | «El Broker envió una respuesta que no se pudo interpretar.» | La respuesta llegó dañada o no correspondía a la solicitud. | Reintente; si se repite, avise al administrador. |
| Sistema central no disponible | «El sistema central no está disponible en este momento. Verifique que esté encendido.» | El Sistema 1 no está registrado en el Broker (error E004). | Avise al administrador. |
| Operación no reconocida | «El sistema central no reconoce esta operación. Contacte al administrador.» | La aplicación y el sistema central no son compatibles (errores E001 o E002). | Avise al administrador. |
| Error del sistema central | «Ocurrió un error en el sistema central.» y detalle opcional. | Falla interna del sistema central (error E999). | Reintente; si persiste, avise al administrador. |
| Error inesperado | «Ocurrió un problema inesperado en el sistema. Intente de nuevo.» | Falla no prevista en la comunicación. | Reintente; si persiste, avise al administrador. |

![Fallo de tiempo de espera agotado](Figura%2035.png)

_Figura 22. Ejemplo de advertencia por tiempo de espera agotado con opción de reintento._

### 10.3 Errores que no ofrecen reintentar

Repetir la operación daría el mismo resultado, por eso solo se muestra un botón de confirmación.

| Qué ve | Causa | Qué hacer |
| --- | --- | --- |
| «No se pudo registrar la venta.» seguido del motivo (por ejemplo, «La mercancía ya fue vendida»). | El sistema central rechazó la venta porque los datos no son válidos (error E003) o la unidad ya no existe o ya se vendió (error E006). | Pulse **Actualizar Listas** y elija otra unidad. |
| «El archivo … ya existe. ¿Desea reemplazarlo?» | Ya hay un archivo PNG con ese nombre en la carpeta elegida. | Elija **Sí** para reemplazarlo o **No** para conservar el existente. |
| «No se pudo guardar el archivo:» seguido de la ruta. | La carpeta es de solo lectura, no permite escribir o la ruta no existe. | Pulse **Aceptar** y elija otra carpeta. |
| «Debe seleccionar una unidad de mercancía, una tienda y un usuario proveedor.» | Validación interna si se intenta registrar sin completar los tres datos. | Complete la unidad, la tienda y el usuario. |

### 10.4 Qué operación falló

La primera frase del mensaje identifica siempre la operación afectada:

| Primera frase | Operación |
| --- | --- |
| «No se pudieron cargar las listas.» | Carga inicial o actualización manual de listas. |
| «No se pudo registrar la venta.» | Registro de venta de la unidad seleccionada. |
| «No se pudo obtener el código QR.» | Consulta de la imagen del código QR. |
| «No se pudo obtener el historial de precios.» | Consulta del historial de precios del producto. |

![Fallo al cargar las listas por servicio desconocido](Figura%20-%20Servicio%20desconocido.png)

_Figura 23. Ejemplo de error al cargar las listas (servicio desconocido)._

![Fallo al cargar las listas por falta de conexión](Figura%2034.png)

_Figura 24. Ejemplo de fallo al cargar las listas sin conexión con el Broker._

![Fallo al obtener el historial de precios](Figura%2036.png)

_Figura 25. Ejemplo de fallo al obtener el historial de precios._

### 10.5 Códigos de error

Si el administrador le solicita el código del error reportado, consulte esta tabla:

| Código | Nombre | Significado | Qué hacer |
| --- | --- | --- | --- |
| E001 | Servicio desconocido | El servicio solicitado no está registrado en el Broker. | Avise al administrador. |
| E002 | Operación no soportada | El servicio no ofrece la operación solicitada. | Avise al administrador. |
| E003 | Parámetros inválidos | Faltan datos, tienen un formato no válido o violan una regla del negocio. | Actualice las listas y elija de nuevo. |
| E004 | Proveedor no registrado | No hay un sistema central disponible. | Avise al administrador. |
| E005 | Tiempo agotado | El sistema central no respondió a tiempo. | Espere unos momentos y reintente. |
| E006 | Recurso no encontrado | La unidad o el dato solicitado no existe o ya fue vendido. | Actualice las listas. |
| E999 | Error interno | Error inesperado en el sistema central. | Reintente y avise si persiste. |

