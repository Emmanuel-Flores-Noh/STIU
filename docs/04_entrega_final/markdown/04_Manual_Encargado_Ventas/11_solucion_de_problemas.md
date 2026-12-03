## 11. Solución de problemas

| Síntoma | Causa probable | Qué hacer |
| --- | --- | --- |
| La aplicación no abre y aparece un error de configuración de red inválida. | Una variable de configuración (`BROKER_HOST`, `BROKER_PORT` o `CLIENT_TIMEOUT_MS`) tiene un valor no válido. | Avise al administrador con el texto exacto del mensaje (sección 3.3). |
| La tabla está vacía. | No hay unidades en almacén, hay un filtro escrito o falló la conexión. | Borre el texto de **Filtrar:**; pulse **Actualizar Listas**; si sigue vacía, avise al administrador. |
| Las listas de tienda o de usuario no tienen opciones. | La carga de datos falló. | Pulse **Actualizar Listas**. Si aparece un error, siga la sección 10. |
| El botón **Registrar venta de unidad seleccionada** no se activa. | Falta elegir la unidad, la tienda o el usuario, o la aplicación está cargando. | Complete los tres datos y espere a que el estado diga «Listo». |
| El botón **Ver historial de precios** no se activa. | No hay una unidad seleccionada. | Haga clic en la fila de una unidad. |
| La unidad vendida ya no aparece. | Es el comportamiento esperado: solo se muestran unidades en almacén. | No requiere acción. |
| La aplicación tarda en responder tras una acción. | El sistema central puede tardar hasta 22 segundos en contestar antes de agotar el tiempo de espera. | Espere; la ventana no se bloquea. Si se agota el tiempo, aparece «Tiempo de espera agotado». |
| El código QR no se ve. | El sistema central envió una imagen vacía o dañada. | Cierre la ventana y ábrala de nuevo; si se repite, avise al administrador. |
| Registré una venta por error. | La aplicación no permite deshacer ventas. | Avise al administrador con el número de serie de la unidad. |

### Cuándo avisar al administrador

Avise cuando un error se repita después de reintentar o cuando el mensaje lo indique. Para atenderlo más rápido, tenga a la mano:

- El texto exacto del mensaje.
- El código de error, si aparece (por ejemplo, E004 o E005).
- La acción que estaba haciendo y la hora aproximada.
- Una captura de pantalla, si es posible.

