## 8. Registrar una venta

En la pestaña **Ventas**, la subpestaña **Registrar venta** muestra las unidades en almacén con las columnas **Número de serie**, **Producto** y **Estado**.

### 8.1 Procedimiento

**Paso 1. Seleccione la unidad.** Haga clic en su fila. Puede usar el campo **Buscar número de serie** para encontrarla.

**Paso 2. Elija la tienda.** Abra la lista **Tienda** y elija la tienda destino.

**Paso 3. Elija el usuario.** Abra la lista **Usuario** y elija a quien registra la venta.

**Paso 4. Registre.** Con los tres datos elegidos, el botón **Registrar venta** se activa. Púlselo.

![Venta lista para registrarse](Figura%2012.png)

_Figura 12. Unidad, tienda y usuario elegidos._

**Paso 5. Confirme.** Aparece la ventana **Confirmar** con «¿Registrar la venta de <serie> (<producto>) en <tienda> a nombre de <usuario>?». Pulse **Sí** para registrar o **No** para cancelar.

![Confirmación de la venta](Figura%2013.png)

_Figura 13. Ventana **Confirmar** de la venta._

### 8.2 Resultado

La línea de estado muestra «Venta registrada: <serie> en <tienda> (aaaa-mm-dd hh:mm).». La unidad desaparece de la lista, pasa a «Vendido» en **Mercancía** y aparece en **Historial**.

![Venta registrada](Figura%2014.png)

_Figura 14. Venta registrada y lista actualizada._

### 8.3 Cuando la venta no se registra

| Qué ve | Causa | Qué hacer |
| --- | --- | --- |
| «La mercancía ya fue vendida.» | Otro equipo vendió la unidad antes, por ejemplo desde el Sistema 2. | Pulse **Actualizar** y elija otra unidad. |
| «La mercancía no existe.», «La tienda no existe.» o «El usuario no existe.» | El dato se eliminó mientras se capturaba la venta. | Pulse **Actualizar** y repita la venta. |

> **Importante.** Una venta registrada no se puede deshacer desde la aplicación. Revise los datos de la ventana **Confirmar** antes de pulsar **Sí**.

