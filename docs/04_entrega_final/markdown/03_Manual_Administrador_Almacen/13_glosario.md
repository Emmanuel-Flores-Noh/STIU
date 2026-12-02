## 13. Glosario

| Término | Significado |
| --- | --- |
| Sistema 1 | Esta aplicación (`sistema-centralizado`): guarda productos, unidades, ventas y precios en MariaDB. |
| Sistema 2 | Aplicación de escritorio del proveedor (`sistema-cliente`) con la que el encargado de ventas registra ventas a través del Broker. |
| Broker | Servicio intermediario por el que el Sistema 2 se comunica con el Sistema 1. |
| Producto | Artículo del catálogo, con nombre, descripción y precio actual. |
| Unidad de mercancía | Pieza individual de un producto, identificada por un número de serie. |
| Número de serie | Identificador único de una unidad, por ejemplo `SN-UADY-0001`. |
| Estado | Situación de una unidad: «En almacén» o «Vendido». |
| Código QR | Imagen PNG que identifica la unidad y su producto para seguir su trazabilidad. |
| Tienda | Tienda o almacén de la UADY a la que se vende una unidad. |
| Historial de ventas | Lista de las ventas registradas con su unidad, tienda, usuario y fecha. |
| Historial de precios | Lista de los precios anteriores de un producto, con la fecha de cada cambio. |
| Línea de estado | Texto al pie de cada pestaña que indica cuántos registros se ven o si la aplicación está trabajando. |
