## 5. Consultar y filtrar el inventario

### 5.1 Revisar la tabla

La tabla muestra únicamente unidades con estado «En almacén». Cada fila es una unidad con su número de serie y el nombre de su producto. Una unidad vendida deja de aparecer en cuanto se actualizan las listas.

Para elegir una unidad, haga clic sobre su fila. Para ver su código QR, haga doble clic (sección 7).

### 5.2 Filtrar por serie o por producto

1. Haga clic en el campo **Filtrar:**.
2. Escriba parte del número de serie o del nombre del producto.
3. La tabla se actualiza al instante con cada tecla que escribe.
4. Para ver todas las unidades de nuevo, borre el texto.

Reglas de la búsqueda:

- Basta con una parte del texto: encuentra coincidencias parciales.
- No distingue mayúsculas de minúsculas ni acentos.
- Busca tanto en el número de serie como en el nombre del producto.
- Con el campo vacío o solo con espacios se muestran todas las unidades.

Ejemplos de filtrado:

| Si escribe | La tabla muestra |
| --- | --- |
| `lenovo` | Unidades de *Laptop Lenovo ThinkPad E14* (por ejemplo, SN-UADY-0001) |
| `0005` | SN-UADY-0005 (*Silla ergonomica*) |
| `ergonómica` | Unidades de *Silla ergonomica* (como SN-UADY-0005 y SN-UADY-0006) |
| `thinkpad` | Unidades correspondientes a *Laptop Lenovo ThinkPad E14* |

![Tabla filtrada por producto sin distinguir acentos](Figura%205.png)

_Figura 4. Tabla filtrada por producto sin distinguir acentos._

### 5.3 Cuando no hay resultados

Si nada coincide con lo escrito (o si se introducen caracteres sin coincidencia), la tabla queda vacía sin arrojar errores. El filtro solo cambia lo que usted ve y no modifica el inventario. Borre o corrija el texto para volver a ver las unidades.

![Tabla vacía por un filtro sin coincidencias](Figura%206.png)

_Figura 5. Tabla vacía por un filtro sin coincidencias._

