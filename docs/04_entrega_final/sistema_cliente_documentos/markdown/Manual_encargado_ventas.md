# Manual del encargado de ventas

**Sistema de Trazabilidad e Inventarios UADY (STIU) · Sistema 2: Registro de Ventas del Proveedor**

Guía de uso para el personal que registra las ventas de mercancía a las tiendas de la Universidad Autónoma de Yucatán.

## Ficha del documento

| Concepto | Detalle |
| --- | --- |
| Documento | Manual del encargado de ventas |
| Sistema documentado | Sistema 2: aplicación de escritorio del proveedor (`sistema-cliente`) |
| Dirigido a | Encargados de ventas (usuarios con rol Proveedor) |
| Versión del software | v1.0.1 |
| Versión del manual | 1.0 |
| Fecha | 1 de diciembre de 2026 |
| Elaborado por | Andre |
| Revisado por | Adrian |

## Control de versiones

| Versión | Fecha | Cambios | Responsable |
| --- | --- | --- | --- |
| 0.1 | 30 de noviembre de 2026 | Boceto inicial con la estructura y los mensajes de error. | Andre |
| 0.2 | 1 de diciembre de 2026 | Rediseño detallado y estructuración de vistas de pantalla. | Andre |
| 1.0 | 1 de diciembre de 2026 | Versión final integrada con capturas de pantalla y validación funcional. | Andre / Revisó: Adrian |

## Contenido

1. Introducción
2. Antes de empezar
3. Abrir la aplicación
4. Conozca la ventana principal
5. Consultar y filtrar el inventario
6. Registrar una venta
7. Consultar y guardar el código QR
8. Consultar el historial de precios
9. Actualizar las listas
10. Mensajes del sistema
11. Solución de problemas
12. Glosario

---

## 1. Introducción

### 1.1 Propósito

Este manual explica cómo usar el Sistema 2 para registrar la venta de una unidad de mercancía a una tienda, consultar su código QR y revisar el historial de precios de su producto. También describe cada mensaje que la aplicación puede mostrar y qué hacer en cada caso.

### 1.2 A quién va dirigido

Al encargado de ventas del proveedor. No se necesitan conocimientos técnicos: basta con saber usar ventanas, listas desplegables y botones.

### 1.3 Qué puede y qué no puede hacer

| Puede | No puede |
| --- | --- |
| Ver las unidades que están en almacén. | Dar de alta productos o unidades (se hace en el Sistema 1). |
| Filtrar unidades por número de serie o por producto. | Modificar precios ni tiendas. |
| Registrar la venta de una unidad a una tienda. | Deshacer una venta ya registrada. |
| Ver y guardar el código QR de una unidad. | Iniciar sesión: el usuario se elige de una lista. |
| Consultar el historial de precios de un producto. | Conectarse directamente al sistema central: todo pasa por el Broker. |

### 1.4 Convenciones de este manual

| Elemento | Cómo se ve | Para qué sirve |
| --- | --- | --- |
| Nombres en pantalla | **Negritas**, tal como aparecen en la aplicación, por ejemplo **Actualizar Listas**. | Identificar botones, campos y ventanas. |
| Mensajes del sistema | Texto entre comillas angulares, por ejemplo «Listo». | Reconocer lo que la aplicación escribe. |
| Nota | Recuadro que empieza con **Nota.** | Información complementaria. |
| Importante | Recuadro que empieza con **Importante.** | Algo que evita errores o pérdida de información. |

---

## 2. Antes de empezar

### 2.1 Requisitos

| Elemento | Detalle |
| --- | --- |
| Equipo | Computadora con pantalla y Java 21 o superior instalado. |
| Sistema central | Broker encendido (puerto 5000 por defecto) y Sistema 1 con su base de datos. Los enciende el administrador, por ejemplo con `docker compose up`. |
| Red | Conexión con el equipo donde corre el Broker. |
| Usuario | No hay inicio de sesión: usted elegirá su nombre de una lista al registrar cada venta. |

### 2.2 Configuración de la conexión

La aplicación se conecta al Broker con valores que normalmente no se cambian. Solo el administrador debe modificarlos mediante variables de entorno.

| Variable | Para qué sirve | Valor por defecto | Condición |
| --- | --- | --- | --- |
| `BROKER_HOST` | Dirección del equipo del Broker. | `localhost` | No puede quedar vacía. |
| `BROKER_PORT` | Puerto del Broker. | `5000` | Número entre 1 y 65535. |
| `CLIENT_TIMEOUT_MS` | Tiempo máximo de espera de una respuesta, en milisegundos. | `22000` | Número mayor que 0. Se recomienda no bajar de 22,000. |

> **Importante.** Si el tiempo de espera es menor que 22,000 ms, la aplicación puede rendirse antes de que el Broker termine sus reintentos y mostrar «Tiempo de espera agotado» aunque el sistema central responda.

### 2.3 Lista de verificación previa

- El Broker está encendido.
- El Sistema 1 y su base de datos están encendidos.
- Hay al menos una unidad en almacén registrada en el Sistema 1.
- Java 21 o superior está instalado.
- Tiene una carpeta con permisos de escritura donde pueda guardar archivos si va a exportar códigos QR.

> **Nota.** Si no sabe cómo comprobar alguno de estos puntos, solicítelo al administrador.

---

## 3. Abrir la aplicación

### 3.1 Procedimiento

1. Ejecute el Sistema 2 mediante el archivo ejecutable `.jar` o desde el entorno de desarrollo (IDE) configurado por el administrador.
2. Se abre la ventana **Módulo de Proveedor - Registro y Trazabilidad de Ventas**. Mientras se piden los datos al sistema central, el indicador de estado muestra «Cargando...» y los controles de acción permanecen deshabilitados.
3. Espere a que el indicador de estado cambie a «Listo». En ese momento la tabla muestra las unidades en almacén y las listas **Tienda Destino** y **Usuario Proveedor** ya tienen opciones.

![Ventana principal lista para usarse](../imagenes/Figura%200.png)

_Figura 1. Ventana principal cargada y lista para usarse._

### 3.2 Qué ocurre durante la carga

La aplicación consulta tres cosas al sistema central: las tiendas, los usuarios con rol Proveedor y las unidades en almacén. Lo hace en segundo plano, por lo que la ventana no se congela. Incluso con 1,000 unidades disponibles en inventario, la carga termina en menos de 2 a 3 segundos.

### 3.3 Si la aplicación no abre

Si alguna variable de configuración tiene un valor no válido (por ejemplo, `CLIENT_TIMEOUT_MS=-99`), aparece una ventana de error con el motivo y la aplicación se cierra. No intente repetirlo: avise al administrador y dígale lo que dice el mensaje.

![Aviso de configuración inválida al iniciar](../imagenes/Figura%20-%20No%20se%20pudo%20iniciar%20sesion.png)

_Figura 2. Aviso de configuración de red inválida al iniciar._

### 3.4 Si las listas no se cargan

Si el indicador de estado muestra «No se pudieron cargar las listas.» y aparece una ventana de advertencia, consulte la sección 10.

---

## 4. Conozca la ventana principal

La ventana principal reúne todo lo necesario para registrar una venta. La figura 3 numera sus zonas y la tabla siguiente explica cada una.

![Zonas de la ventana principal](../imagenes/Figura%204.png)

_Figura 3. Zonas de la ventana principal._

| N.º | Zona | Qué contiene | Para qué sirve |
| --- | --- | --- | --- |
| 1 | Encabezado | Título del módulo e instrucción: «Seleccione una unidad disponible, verifique su código QR con doble clic y registre la venta.» | Resume el flujo de trabajo. |
| 2 | Campo **Filtrar:** | Cuadro de texto con la ayuda «Buscar por serie o producto...». | Reduce la tabla a las unidades que coinciden con lo que escribe. |
| 3 | Botón **Actualizar Listas** | Botón en la barra superior. | Vuelve a pedir tiendas, usuarios e inventario al sistema central. |
| 4 | Indicador de estado | Texto «Cargando...», «Listo» o un aviso de error. | Informa si la aplicación está trabajando o lista. |
| 5 | Tabla de inventario | Columnas **Número de serie**, **Producto** y **Estado**. | Muestra las unidades en almacén; aquí elige la unidad a vender. |
| 6 | Listas **Tienda Destino:** y **Usuario Proveedor:** | Dos listas desplegables. | Elegir a qué tienda se vende y quién registra la venta. |
| 7 | Botones de acción | **Registrar venta de unidad seleccionada** y **Ver historial de precios**. | Ejecutan la venta y consultan el historial del producto de la unidad elegida. |

> **Nota.** Los botones de la zona 7 se desactivan mientras la aplicación está cargando datos o cuando falta algún dato necesario. No es un error: se activan solos al completar la selección.

---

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

![Tabla filtrada por producto sin distinguir acentos](../imagenes/Figura%205.png)

_Figura 4. Tabla filtrada por producto sin distinguir acentos._

### 5.3 Cuando no hay resultados

Si nada coincide con lo escrito (o si se introducen caracteres sin coincidencia), la tabla queda vacía sin arrojar errores. El filtro solo cambia lo que usted ve y no modifica el inventario. Borre o corrija el texto para volver a ver las unidades.

![Tabla vacía por un filtro sin coincidencias](../imagenes/Figura%206.png)

_Figura 5. Tabla vacía por un filtro sin coincidencias._

---

## 6. Registrar una venta

Registrar una venta toma cuatro acciones: elegir la unidad, elegir la tienda, elegir su nombre y pulsar el botón de registro.

### 6.1 Antes de registrar

- Compruebe que el indicador de estado diga «Listo».
- Tenga claro el número de serie de la unidad y la tienda destino.

### 6.2 Procedimiento

**Paso 1. Seleccione la unidad.** Haga clic sobre la fila de la unidad en la tabla. La fila queda resaltada.

![Paso 1: unidad seleccionada](../imagenes/Figura%207.png)

_Figura 6. Paso 1: unidad seleccionada (SN-UADY-0003)._

**Paso 2. Elija la tienda.** Abra la lista **Tienda Destino:** y elija la tienda a la que se vende la unidad.

![Paso 2: lista de tiendas desplegada](../imagenes/Figura%208.png)

_Figura 7. Paso 2: lista de tiendas desplegada._

**Paso 3. Elija su nombre.** Abra la lista **Usuario Proveedor:** y elija su nombre. La lista muestra nombre y apellido paterno, por ejemplo «Emmanuel Flores».

![Paso 3: lista de usuarios desplegada](../imagenes/Figura%209.png)

_Figura 8. Paso 3: lista de usuarios desplegada._

**Paso 4. Pulse el botón de registro.** Cuando los tres datos están elegidos, el botón **Registrar venta de unidad seleccionada** se activa. Haga clic en él una sola vez.

![Paso 4: botón de registro habilitado](../imagenes/Figura%2010.png)

_Figura 9. Paso 4: botón de registro habilitado._

> **Nota.** Mientras falte la unidad, la tienda o el usuario, el botón permanece desactivado. Con eso se evita enviar ventas incompletas.

### 6.3 Resultado de una venta exitosa

Aparece una ventana de confirmación con el mensaje «Venta registrada con éxito» y, debajo, la unidad con su producto, la tienda y la fecha y hora con formato `dd/MM/aaaa HH:mm`.

![Confirmación de venta registrada](../imagenes/Figura%2011.png)

_Figura 10. Confirmación de venta registrada._

Al cerrar el mensaje pulsando **Aceptar**, el formulario se limpia y las listas se actualizan automáticamente: la unidad vendida ya no aparece en la tabla.

![Tabla actualizada tras la venta](../imagenes/Figura%2012.png)

_Figura 11. Tabla actualizada tras la venta (la unidad SN-UADY-0003 ya no figura en almacén)._

### 6.4 Cuando la venta no se registra

| Situación | Qué ve | Qué hacer |
| --- | --- | --- |
| El sistema central rechaza la venta (por ejemplo, la unidad ya fue vendida desde otro equipo). | Ventana de error que empieza con «No se pudo registrar la venta.» y explica la causa («La mercancía ya fue vendida»). No ofrece reintentar. | Pulse **Actualizar Listas**, elija otra unidad y vuelva a empezar. |
| Falla la conexión o el sistema central tarda demasiado. | Ventana de advertencia con el motivo y la pregunta «¿Desea reintentar la operación?» (**Sí** / **No**). | Lea la sección 6.5 antes de responder. |

![Venta rechazada por el sistema central](../imagenes/Figura%2013.png)

_Figura 12. Venta rechazada por el sistema central._

![Pregunta de reintento tras un fallo de red](../imagenes/Figura%2014.png)

_Figura 13. Pregunta de reintento tras un fallo de conexión con el servidor central._

### 6.5 Reglas que protegen sus ventas

> **Importante.**
>
> - Pulsar el botón varias veces no envía la venta varias veces: mientras una solicitud está en curso, el sistema bloquea envíos duplicados.
> - La aplicación nunca reenvía una venta por su cuenta. Solo vuelve a intentarlo si usted responde **Sí**.
> - Si hubo un error de red, la venta pudo haberse registrado aunque no haya visto la confirmación. Antes de responder **Sí**, elija **No**, pulse **Actualizar Listas** y compruebe si la unidad sigue en la tabla.
> - Una venta registrada no se puede deshacer desde esta aplicación.

---

## 7. Consultar y guardar el código QR

Cada unidad tiene un código QR que permite seguir su trazabilidad. Puede verlo y guardarlo como imagen PNG.

### 7.1 Ver el código QR

1. Haga **doble clic** sobre la fila de la unidad en la tabla.
2. Se abre la ventana del código QR con el número de serie, el nombre del producto y la imagen del código.
3. Pulse **Cerrar** para volver a la ventana principal.

![Ventana del código QR](../imagenes/Figura%2015.png)

_Figura 14. Ventana del código QR._

### 7.2 Guardar el código QR como imagen

1. En la ventana del código QR, pulse **Guardar png como**.
2. En el cuadro de diálogo, elija la carpeta destino. Por defecto, la aplicación propone el nombre del archivo utilizando el número de serie de la unidad (por ejemplo, `SN-UADY-0001.png`) y filtra archivos de tipo **Imagen PNG**.
3. Confirme pulsando **Guardar**.
4. Aparece un aviso de confirmación con el texto «Código QR guardado en:» y la ruta completa del archivo.

![Cuadro de diálogo para guardar el QR](../imagenes/Figura%2016.png)

_Figura 15. Cuadro de diálogo para guardar el QR._

![Confirmación de archivo guardado](../imagenes/Figura%2017.png)

_Figura 16. Confirmación de archivo guardado._

Casos especiales al guardar:

| Situación | Qué ocurre |
| --- | --- |
| Escribe un nombre sin la extensión `.png`. | La aplicación agrega automáticamente la extensión `.png`. |
| Ya existe un archivo con ese nombre. | Aparece un aviso: «El archivo … ya existe. ¿Desea reemplazarlo?». Con **Sí** se reemplaza; con **No** no cambia nada. |
| Cancela el cuadro de diálogo. | No se crea ningún archivo y regresa a la vista del código QR. |
| El número de serie contiene caracteres no válidos para un nombre de archivo (como `/`). | La aplicación los sustituye por guiones bajos (`_`) para proponer un nombre seguro. |

![Pregunta de reemplazo de archivo](../imagenes/Figura%2018.png)

_Figura 17. Pregunta de reemplazo de archivo existente._

### 7.3 Si algo falla

- **Imagen no disponible.** Si el sistema central envía una imagen vacía o dañada que no se puede mostrar, la ventana indica «No se pudo mostrar la imagen del código QR.», conserva el número de serie y el producto, y desactiva el botón **Guardar png como**.
- **No se pudo guardar.** Si la carpeta es de solo lectura, no permite escribir o la ruta no existe, aparece un aviso con «No se pudo guardar el archivo:» y la ruta afectada. Cierre el aviso y elija otra carpeta.
- **No se pudo obtener el código.** Si falla la consulta de red al pedir el QR, aparece «No se pudo obtener el código QR.» con opción de reintentar (sección 10).

![Error al guardar el archivo](../imagenes/Figura%2020.png)

_Figura 18. Error al guardar el archivo en una ruta sin permisos o inexistente._

---

## 8. Consultar el historial de precios

El historial muestra cuánto costaba antes el producto de la unidad elegida. Pertenece al producto, no a la unidad: todas las unidades del mismo producto muestran el mismo historial.

### 8.1 Procedimiento

1. Seleccione una unidad en la tabla.
2. Pulse **Ver historial de precios**. El botón está desactivado si no hay una unidad seleccionada.
3. Se abre la ventana con el historial del producto.

La ventana muestra:

- El nombre del producto.
- **Precio actual:** en pesos mexicanos.
- Una tabla con las columnas **Fecha** y **Precio anterior**, ordenada del cambio más antiguo al más reciente. La fecha tiene el formato `dd/MM/aaaa HH:mm`.

![Historial de un producto con cambios de precio](../imagenes/Figura%2021.png)

_Figura 19. Historial de un producto con cambios de precio._

### 8.2 Producto sin cambios de precio

Si el precio del producto nunca ha cambiado (o no existen registros previos), la ventana muestra solo el precio actual y el texto «Este producto no ha cambiado de precio.»

![Historial de un producto sin cambios](../imagenes/Figura%2022.png)

_Figura 20. Historial de un producto sin cambios._

### 8.3 Si falla la consulta

Si ocurre un problema de comunicación al consultar el historial, aparece el mensaje «No se pudo obtener el historial de precios.» con el detalle de la falla y opción de reintentar (sección 10).

---

## 9. Actualizar las listas

Pulse **Actualizar Listas** cuando:

- Sabe que otro equipo vendió o registró unidades.
- Una unidad que espera no aparece en la tabla.
- Hubo un error de conexión y quiere confirmar el estado de una unidad.

**Qué ocurre:** la aplicación vuelve a pedir tiendas, usuarios e inventario al sistema central. Durante la petición, el indicador de estado cambia a «Cargando...» y los botones inferiores se desactivan; al completarse (habitualmente en menos de 2 segundos), el indicador vuelve a «Listo».

![Actualización de listas completada](../imagenes/Figura%2023.png)

_Figura 21. Vista de la ventana tras pulsar Actualizar Listas._

> **Nota.** Puede escribir en el campo **Filtrar:** mientras se actualiza; la ventana no se bloquea.

---

## 10. Mensajes del sistema

La aplicación nunca muestra código técnico (como JSON) ni trazas internas sin explicación. Todos los mensajes de error empiezan con una frase en español que indica qué operación falló, seguida de la causa y, cuando corresponde, la pregunta de reintento.

### 10.1 Mensajes de éxito e información

| Mensaje | Ventana o lugar | Cuándo aparece |
| --- | --- | --- |
| «Cargando...» | Indicador de estado | Mientras se consultan tiendas, usuarios e inventario. |
| «Listo» | Indicador de estado | Cuando terminó la carga y puede trabajar. |
| «Venta registrada con éxito» | Confirmación de venta | Al registrarse una venta. Incluye unidad, producto, tienda y fecha. |
| «Código QR guardado en:» | Confirmación de guardado | Al guardar el QR como PNG. Indica la ruta completa del archivo. |
| «Este producto no ha cambiado de precio.» | Historial de precios | El producto no tiene registros de cambios de precio. |

### 10.2 Errores que ofrecen reintentar

Estas ventanas muestran el motivo del fallo y la pregunta «¿Desea reintentar la operación?» con los botones **Sí** y **No**. La opción marcada por defecto es **No**: la aplicación solo reintenta si usted elige **Sí**.

| Situación / Título | Texto en pantalla | Causa | Qué hacer |
| --- | --- | --- | --- |
| Tiempo de espera agotado (cliente) | «El servidor tardó demasiado en responder. Intente de nuevo en unos momentos.» | El sistema no contestó dentro del tiempo permitido (`CLIENT_TIMEOUT_MS`). | Espere unos instantes y elija **Sí**. |
| Tiempo de espera agotado (Broker) | «El sistema central no respondió a tiempo (error E005): …» | El Broker no obtuvo respuesta del sistema central. | Espere unos instantes y elija **Sí**; si persiste, avise al administrador. |
| Sin conexión con el Broker | «No hay conexión con el servidor central. Verifique que el Broker esté encendido.» | La aplicación no pudo conectarse con el Broker. | Revise la red y avise al administrador si continúa. |
| Conexión interrumpida | «Se perdió la conexión con el Broker antes de recibir la respuesta.» | La conexión se cortó a mitad de la operación. | Si era una venta, siga la sección 6.5 antes de reintentar. |
| Respuesta no válida | «El Broker envió una respuesta que no se pudo interpretar.» | La respuesta llegó dañada o no correspondía a la solicitud. | Reintente; si se repite, avise al administrador. |
| Sistema central no disponible | «El sistema central no está disponible en este momento. Verifique que esté encendido.» | El Sistema 1 no está registrado en el Broker (error E004). | Avise al administrador. |
| Operación no reconocida | «El sistema central no reconoce esta operación. Contacte al administrador.» | La aplicación y el sistema central no son compatibles (errores E001 o E002). | Avise al administrador. |
| Error del sistema central | «Ocurrió un error en el sistema central.» y detalle opcional. | Falla interna del sistema central (error E999). | Reintente; si persiste, avise al administrador. |
| Error inesperado | «Ocurrió un problema inesperado en el sistema. Intente de nuevo.» | Falla no prevista en la comunicación. | Reintente; si persiste, avise al administrador. |

![Fallo de tiempo de espera agotado](../imagenes/Figura%2035.png)

_Figura 22. Ejemplo de advertencia por tiempo de espera agotado con opción de reintento._

### 10.3 Errores que no ofrecen reintentar

Repetir la operación daría el mismo resultado, por eso solo se muestra un botón de confirmación.

| Qué ve | Causa | Qué hacer |
| --- | --- | --- |
| «No se pudo registrar la venta.» seguido del motivo (por ejemplo, «La mercancía ya fue vendida»). | El sistema central rechazó la venta porque los datos no son válidos (error E003) o la unidad ya no existe o ya se vendió (error E006). | Pulse **Actualizar Listas** y elija otra unidad. |
| «El archivo … ya existe. ¿Desea reemplazarlo?» | Ya hay un archivo PNG con ese nombre en la carpeta elegida. | Elija **Sí** para reemplazarlo o **No** para conservar el existente. |
| «No se pudo guardar el archivo:» seguido de la ruta. | La carpeta es de solo lectura, no permite escribir o la ruta no existe. | Pulse **Aceptar** y elija otra carpeta. |
| «Debe seleccionar una unidad de mercancía, una tienda y un usuario proveedor.» | Validación interna si se intenta registrar sin completar los tres datos. | Complete la unidad, la tienda y el usuario. |

### 10.4 Qué operación falló

La primera frase del mensaje identifica siempre la operación afectada:

| Primera frase | Operación |
| --- | --- |
| «No se pudieron cargar las listas.» | Carga inicial o actualización manual de listas. |
| «No se pudo registrar la venta.» | Registro de venta de la unidad seleccionada. |
| «No se pudo obtener el código QR.» | Consulta de la imagen del código QR. |
| «No se pudo obtener el historial de precios.» | Consulta del historial de precios del producto. |

![Fallo al cargar las listas por servicio desconocido](../imagenes/Figura%20-%20Servicio%20desconocido.png)

_Figura 23. Ejemplo de error al cargar las listas (servicio desconocido)._

![Fallo al cargar las listas por falta de conexión](../imagenes/Figura%2034.png)

_Figura 24. Ejemplo de fallo al cargar las listas sin conexión con el Broker._

![Fallo al obtener el historial de precios](../imagenes/Figura%2036.png)

_Figura 25. Ejemplo de fallo al obtener el historial de precios._

### 10.5 Códigos de error

Si el administrador le solicita el código del error reportado, consulte esta tabla:

| Código | Nombre | Significado | Qué hacer |
| --- | --- | --- | --- |
| E001 | Servicio desconocido | El servicio solicitado no está registrado en el Broker. | Avise al administrador. |
| E002 | Operación no soportada | El servicio no ofrece la operación solicitada. | Avise al administrador. |
| E003 | Parámetros inválidos | Faltan datos, tienen un formato no válido o violan una regla del negocio. | Actualice las listas y elija de nuevo. |
| E004 | Proveedor no registrado | No hay un sistema central disponible. | Avise al administrador. |
| E005 | Tiempo agotado | El sistema central no respondió a tiempo. | Espere unos momentos y reintente. |
| E006 | Recurso no encontrado | La unidad o el dato solicitado no existe o ya fue vendido. | Actualice las listas. |
| E999 | Error interno | Error inesperado en el sistema central. | Reintente y avise si persiste. |

---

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

---

## 12. Glosario

| Término | Significado |
| --- | --- |
| Sistema 1 | Sistema central del proveedor: guarda productos, unidades, ventas y precios. |
| Sistema 2 | Esta aplicación de escritorio (`sistema-cliente`), que usa el encargado de ventas. |
| Broker | Servicio intermediario por el que el Sistema 2 se comunica con el Sistema 1. La aplicación solo conoce al Broker. |
| Unidad de mercancía | Pieza individual de un producto, identificada por un número de serie. |
| Número de serie | Identificador único de una unidad, por ejemplo `SN-UADY-0001`. |
| Estado | Situación de una unidad: «En almacén» o «Vendido». |
| Producto | Artículo del catálogo, con nombre y precio actual. Varias unidades pueden pertenecer al mismo producto. |
| Tienda destino | Tienda o almacén de la UADY a la que se vende la unidad. |
| Usuario proveedor | Encargado de ventas que registra la venta. Se elige de una lista desplegable. |
| Código QR | Imagen que identifica la unidad y su producto para seguir su trazabilidad. |
| Historial de precios | Lista de los precios anteriores de un producto, con la fecha de cada cambio. |
| Tiempo de espera | Tiempo máximo que la aplicación espera una respuesta antes de avisar que se agotó. |
| Reintento | Repetir una operación que falló. Solo ocurre si usted elige **Sí**. |