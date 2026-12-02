## 7. Consultar y exportar el código QR

Cada unidad tiene un código QR en PNG que identifica su número de serie y su producto.

### 7.1 Ver el código QR

1. En la pestaña **Mercancía**, seleccione la unidad. El botón **Ver QR** se activa.
2. Pulse **Ver QR** (o haga doble clic en la fila).
3. Se abre la ventana **Código QR - <serie>** con el nombre del producto, el **ID del producto**, el **Número de serie** y la imagen del código.
4. Pulse **Cerrar** para volver.

![Ventana del código QR](Figura%208.png)

_Figura 8. Ventana del código QR._

> **Nota.** Si la columna **QR** dice «Pendiente», el código se genera al pulsar **Ver QR** y la columna cambia a «Generado».

### 7.2 Guardar el código QR como PNG

1. En la ventana del código QR, pulse **Guardar PNG como...**.
2. Se abre **Guardar código QR como PNG**, que propone el nombre del archivo con el número de serie, por ejemplo `SN-UADY-0001.png`.
3. Elija la carpeta y pulse **Guardar** (**Save** si el equipo está en inglés; los botones de este cuadro siguen el idioma del sistema operativo).
4. Aparece el aviso «El código QR se guardó correctamente.».

![Cuadro para guardar el QR](Figura%209.png)

_Figura 9. Cuadro **Guardar código QR como PNG**._

![Confirmación de QR guardado](Figura%2010.png)

_Figura 10. Confirmación de QR guardado._

Casos especiales al guardar:

| Situación | Qué ocurre |
| --- | --- |
| Ya existe un archivo con ese nombre. | Se reemplaza sin preguntar. |
| Cancela el cuadro. | No se crea ningún archivo y regresa a la ventana del código QR. |
| La carpeta no permite escribir o no existe. | Aparece la ventana **Error al guardar** con «No se pudo guardar el código QR: <causa>». Elija otra carpeta. |

![Error al guardar el QR](Figura%2011.png)

_Figura 11. Error al guardar el QR en una carpeta sin permisos._

