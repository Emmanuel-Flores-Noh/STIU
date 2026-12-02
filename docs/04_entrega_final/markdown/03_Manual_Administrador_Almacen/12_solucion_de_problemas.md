## 12. Solución de problemas

| Síntoma | Causa probable | Qué hacer |
| --- | --- | --- |
| La aplicación no abre y la consola muestra «Configuracion invalida…». | Una variable de entorno falta o tiene un valor no válido. | Corrija la variable indicada (sección 2.2). |
| Todas las pestañas muestran «No se pudieron cargar…». | MariaDB está apagada o la contraseña no coincide. | Encienda MariaDB y revise `DB_USER` y `DB_PASSWORD`. Si cambió la contraseña en `.env` después de crear la base, recree el volumen con `docker compose down -v`. |
| El formulario **Registrar unidad** está desactivado. | No hay productos registrados. | Cree un producto (sección 5.2). |
| El botón **Editar**, **Ver QR** o **Abrir QR** no se activa. | No hay una fila seleccionada. | Haga clic en una fila. |
| El botón **Registrar venta** no se activa. | Falta la unidad, la tienda o el usuario. | Complete los tres datos. |
| Las listas **Tienda** o **Usuario** están vacías. | No hay tiendas o usuarios en la base de datos. | Agréguelos en la base de datos y pulse **Actualizar**. |
| Una unidad registrada no aparece en la tabla. | Los filtros de **Mercancía** la ocultan. | Cambie **Producto** y **Estado** a **Todos** y borre la búsqueda. |
| El historial de ventas no muestra nada con fechas escritas. | Una fecha tiene formato incorrecto o el rango no tiene ventas. | Escriba las fechas como `aaaa-mm-dd`. |
| El Sistema 2 no puede conectarse al Sistema 1. | El Broker está apagado o no localiza al Sistema 1. | Encienda el Broker y revise `BROKER_HOST`, `SERVICE_HOST` y `SERVICE_PORT`. |
| Registré una venta por error. | La aplicación no permite deshacer ventas. | Corríjala directamente en la base de datos. |

