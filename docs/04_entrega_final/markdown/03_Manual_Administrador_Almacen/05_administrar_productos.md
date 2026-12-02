## 5. Administrar productos

La pestaña **Productos** muestra el catálogo con las columnas **Nombre**, **Descripción**, **Precio actual** y **Unidades** (cantidad de unidades registradas del producto).

### 5.1 Buscar un producto

Escriba en el campo **Buscar por nombre**. La tabla se filtra con cada tecla. Si nada coincide, la línea de estado muestra «Ningún producto coincide con «…».». Borre el texto para ver todos los productos.

### 5.2 Crear un producto

**Paso 1. Abra el formulario.** Pulse **Nuevo**. Se abre la ventana **Nuevo producto**.

**Paso 2. Escriba los datos.**

| Campo | Obligatorio | Reglas |
| --- | --- | --- |
| **Nombre \*** | Sí | Máximo 150 caracteres. |
| **Descripción** | No | Texto libre. |
| **Precio (MXN) \*** | Sí | Mayor que 0, con máximo 2 decimales y hasta 99999999.99. Acepta `$`, espacios y comas de miles, por ejemplo `$1,250.50`. |

![Formulario Nuevo producto](Figura%203.png)

_Figura 3. Formulario **Nuevo producto** con los datos capturados._

**Paso 3. Guarde.** Pulse **Guardar**. La ventana se cierra y el producto aparece seleccionado en la tabla. Si un dato no es válido, el mensaje aparece en rojo debajo del campo y la ventana sigue abierta para corregirlo.

![Formulario con errores de validación](Figura%204.png)

_Figura 4. Errores de validación debajo de los campos; son los mismos al crear y al editar._

Mensajes de validación:

| Mensaje | Cuándo aparece |
| --- | --- |
| «El nombre es obligatorio.» | El nombre está vacío o solo tiene espacios. |
| «El nombre admite como máximo 150 caracteres.» | El nombre es demasiado largo. |
| «El precio debe ser mayor que 0.» | El precio es 0 o negativo. |
| «El precio admite como máximo 2 decimales.» | El precio tiene más de dos decimales. |
| «El precio no puede ser mayor que 99999999.99.» | El precio excede el máximo. |
| «Escribe un precio válido, por ejemplo 1250.50.» | El precio no es un número, por ejemplo `abc` o `1,25`. |

### 5.3 Editar un producto

1. Seleccione el producto en la tabla. El botón **Editar** se activa.
2. Pulse **Editar** (o haga doble clic en la fila). Se abre la ventana **Editar producto** con los datos actuales.
3. Cambie los datos y pulse **Guardar**.

> **Importante.** Si cambia el precio, el precio anterior se guarda en el historial de precios del producto (sección 10). Si guarda sin cambiar el precio, no se agrega ningún registro.

Si otro administrador modificó el producto al mismo tiempo, o el producto ya no existe, aparece «El producto ya no existe; actualiza la lista e inténtalo de nuevo.». Pulse **Actualizar** y repita la edición.

### 5.4 Actualizar la lista

Pulse **Actualizar** para volver a leer los productos de la base de datos, por ejemplo si otro equipo hizo cambios.

