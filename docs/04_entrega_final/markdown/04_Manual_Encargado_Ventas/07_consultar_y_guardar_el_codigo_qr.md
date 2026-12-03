## 7. Consultar y guardar el código QR

Cada unidad tiene un código QR que permite seguir su trazabilidad. Puede verlo y guardarlo como imagen PNG.

### 7.1 Ver el código QR

1. Haga **doble clic** sobre la fila de la unidad en la tabla.
2. Se abre la ventana del código QR con el número de serie, el nombre del producto y la imagen del código.
3. Pulse **Cerrar** para volver a la ventana principal.

![Ventana del código QR](Figura%2015.png)

_Figura 14. Ventana del código QR._

### 7.2 Guardar el código QR como imagen

1. En la ventana del código QR, pulse **Guardar png como**.
2. En el cuadro de diálogo, elija la carpeta destino. Por defecto, la aplicación propone el nombre del archivo utilizando el número de serie de la unidad (por ejemplo, `SN-UADY-0001.png`) y filtra archivos de tipo **Imagen PNG**.
3. Confirme pulsando **Guardar**.
4. Aparece un aviso de confirmación con el texto «Código QR guardado en:» y la ruta completa del archivo.

![Cuadro de diálogo para guardar el QR](Figura%2016.png)

_Figura 15. Cuadro de diálogo para guardar el QR._

![Confirmación de archivo guardado](Figura%2017.png)

_Figura 16. Confirmación de archivo guardado._

Casos especiales al guardar:

| Situación | Qué ocurre |
| --- | --- |
| Escribe un nombre sin la extensión `.png`. | La aplicación agrega automáticamente la extensión `.png`. |
| Ya existe un archivo con ese nombre. | Aparece un aviso: «El archivo … ya existe. ¿Desea reemplazarlo?». Con **Sí** se reemplaza; con **No** no cambia nada. |
| Cancela el cuadro de diálogo. | No se crea ningún archivo y regresa a la vista del código QR. |
| El número de serie contiene caracteres no válidos para un nombre de archivo (como `/`). | La aplicación los sustituye por guiones bajos (`_`) para proponer un nombre seguro. |

![Pregunta de reemplazo de archivo](Figura%2018.png)

_Figura 17. Pregunta de reemplazo de archivo existente._

### 7.3 Si algo falla

- **Imagen no disponible.** Si el sistema central envía una imagen vacía o dañada que no se puede mostrar, la ventana indica «No se pudo mostrar la imagen del código QR.», conserva el número de serie y el producto, y desactiva el botón **Guardar png como**.
- **No se pudo guardar.** Si la carpeta es de solo lectura, no permite escribir o la ruta no existe, aparece un aviso con «No se pudo guardar el archivo:» y la ruta afectada. Cierre el aviso y elija otra carpeta.
- **No se pudo obtener el código.** Si falla la consulta de red al pedir el QR, aparece «No se pudo obtener el código QR.» con opción de reintentar (sección 10).

![Error al guardar el archivo](Figura%2020.png)

_Figura 18. Error al guardar el archivo en una ruta sin permisos o inexistente._

