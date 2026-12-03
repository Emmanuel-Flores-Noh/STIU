## 6. Registrar unidades de mercancía

La pestaña **Mercancía** tiene arriba el formulario **Registrar unidad** y abajo la tabla de unidades con las columnas **Número de serie**, **Producto**, **Estado** («En almacén» o «Vendido») y **QR** («Generado» o «Pendiente»).

### 6.1 Procedimiento

**Paso 1. Elija el producto.** Abra la lista **Producto** del formulario y elija el producto de la unidad.

**Paso 2. Capture el número de serie.** Escanee o escriba el número de serie en el campo **Número de serie**.

**Paso 3. Registre.** Pulse **Registrar** o la tecla Enter. La unidad se guarda con estado «En almacén», se genera su código QR y la línea de estado muestra «Se registró <serie> (<producto>) en almacén.». La nueva unidad queda seleccionada en la tabla.

![Unidad registrada](Figura%205.png)

_Figura 5. Unidad registrada y seleccionada en la tabla._

> **Nota.** Si no hay productos registrados, el formulario está desactivado y muestra «Primero registra un producto en la pestaña Productos.».

Si la unidad no coincide con los filtros de la tabla, la línea de estado agrega «No se muestra con los filtros actuales.».

### 6.2 Errores al registrar

Los errores del número de serie aparecen en rojo debajo del campo:

| Mensaje | Causa | Qué hacer |
| --- | --- | --- |
| «Elige el producto de la unidad.» | No se eligió producto. | Elija un producto. |
| «El número de serie es obligatorio.» | El campo está vacío. | Escriba el número de serie. |
| «El número de serie admite como máximo 100 caracteres.» | El número es demasiado largo. | Corrija el número. |
| «Ya existe una unidad con el número de serie ‘<serie>’.» | El número ya está registrado. No distingue mayúsculas de minúsculas. | Verifique el número de la etiqueta. |
| «El número de serie contiene una ruta no válida.» | Contiene partes de ruta, como `/` o `..`. | Corrija el número. |
| «El número de serie contiene caracteres que no se pueden usar en el nombre del archivo del QR.» | Contiene caracteres no permitidos en nombres de archivo del sistema operativo. | Corrija el número. |
| «El producto seleccionado ya no existe; actualiza la lista.» | El producto se eliminó mientras se capturaba. | Pulse **Actualizar** y elija otro producto. |

![Error de número de serie duplicado](Figura%206.png)

_Figura 6. Error por número de serie duplicado._

### 6.3 Filtrar las unidades

| Control | Qué hace |
| --- | --- |
| Lista **Producto** de la barra | Muestra solo las unidades del producto elegido, o **Todos**. |
| Lista **Estado** | Muestra **Todos**, **En almacén** o **Vendido**. |
| Campo **Buscar número de serie** | Filtra la tabla con cada tecla por parte del número de serie. |
| **Actualizar** | Vuelve a leer las unidades con los filtros actuales. |

La línea de estado indica cuántas unidades se ven, por ejemplo «2 unidades»; si además escribe en la búsqueda, muestra «X de Y unidades». Si ninguna coincide, muestra «No hay unidades con los filtros elegidos.» o «Ninguna unidad coincide con «…».».

![Unidades filtradas por estado](Figura%207.png)

_Figura 7. Unidades filtradas por producto y estado._

