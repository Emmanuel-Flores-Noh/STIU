## 6. Registrar una venta

Registrar una venta toma cuatro acciones: elegir la unidad, elegir la tienda, elegir su nombre y pulsar el botón de registro.

### 6.1 Antes de registrar

- Compruebe que el indicador de estado diga «Listo».
- Tenga claro el número de serie de la unidad y la tienda destino.

### 6.2 Procedimiento

**Paso 1. Seleccione la unidad.** Haga clic sobre la fila de la unidad en la tabla. La fila queda resaltada.

![Paso 1: unidad seleccionada](Figura%207.png)

_Figura 6. Paso 1: unidad seleccionada (SN-UADY-0003)._

**Paso 2. Elija la tienda.** Abra la lista **Tienda Destino:** y elija la tienda a la que se vende la unidad.

![Paso 2: lista de tiendas desplegada](Figura%208.png)

_Figura 7. Paso 2: lista de tiendas desplegada._

**Paso 3. Elija su nombre.** Abra la lista **Usuario Proveedor:** y elija su nombre. La lista muestra nombre y apellido paterno, por ejemplo «Emmanuel Flores».

![Paso 3: lista de usuarios desplegada](Figura%209.png)

_Figura 8. Paso 3: lista de usuarios desplegada._

**Paso 4. Pulse el botón de registro.** Cuando los tres datos están elegidos, el botón **Registrar venta de unidad seleccionada** se activa. Haga clic en él una sola vez.

![Paso 4: botón de registro habilitado](Figura%2010.png)

_Figura 9. Paso 4: botón de registro habilitado._

> **Nota.** Mientras falte la unidad, la tienda o el usuario, el botón permanece desactivado. Con eso se evita enviar ventas incompletas.

### 6.3 Resultado de una venta exitosa

Aparece una ventana de confirmación con el mensaje «Venta registrada con éxito» y, debajo, la unidad con su producto, la tienda y la fecha y hora con formato `dd/MM/aaaa HH:mm`.

![Confirmación de venta registrada](Figura%2011.png)

_Figura 10. Confirmación de venta registrada._

Al cerrar el mensaje pulsando **Aceptar**, el formulario se limpia y las listas se actualizan automáticamente: la unidad vendida ya no aparece en la tabla.

![Tabla actualizada tras la venta](Figura%2012.png)

_Figura 11. Tabla actualizada tras la venta (la unidad SN-UADY-0003 ya no figura en almacén)._

### 6.4 Cuando la venta no se registra

| Situación | Qué ve | Qué hacer |
| --- | --- | --- |
| El sistema central rechaza la venta (por ejemplo, la unidad ya fue vendida desde otro equipo). | Ventana de error que empieza con «No se pudo registrar la venta.» y explica la causa («La mercancía ya fue vendida»). No ofrece reintentar. | Pulse **Actualizar Listas**, elija otra unidad y vuelva a empezar. |
| Falla la conexión o el sistema central tarda demasiado. | Ventana de advertencia con el motivo y la pregunta «¿Desea reintentar la operación?» (**Sí** / **No**). | Lea la sección 6.5 antes de responder. |

![Venta rechazada por el sistema central](Figura%2013.png)

_Figura 12. Venta rechazada por el sistema central._

![Pregunta de reintento tras un fallo de red](Figura%2014.png)

_Figura 13. Pregunta de reintento tras un fallo de conexión con el servidor central._

### 6.5 Reglas que protegen sus ventas

> **Importante.**
>
> - Pulsar el botón varias veces no envía la venta varias veces: mientras una solicitud está en curso, el sistema bloquea envíos duplicados.
> - La aplicación nunca reenvía una venta por su cuenta. Solo vuelve a intentarlo si usted responde **Sí**.
> - Si hubo un error de red, la venta pudo haberse registrado aunque no haya visto la confirmación. Antes de responder **Sí**, elija **No**, pulse **Actualizar Listas** y compruebe si la unidad sigue en la tabla.
> - Una venta registrada no se puede deshacer desde esta aplicación.

