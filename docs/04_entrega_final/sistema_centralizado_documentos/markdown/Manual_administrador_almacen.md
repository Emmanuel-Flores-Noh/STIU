# Manual del administrador de almacén

**Sistema de Trazabilidad e Inventarios UADY (STIU) · Sistema 1: Sistema Centralizado de Almacenes**

Guía de uso para el personal que administra el catálogo de productos, las unidades de mercancía y las ventas del almacén de la Universidad Autónoma de Yucatán.

## Ficha del documento

| Concepto | Detalle |
| --- | --- |
| Documento | Manual del administrador de almacén |
| Sistema documentado | Sistema 1: aplicación de escritorio del almacén (`sistema-centralizado`) |
| Dirigido a | Administradores de almacén |
| Versión del software | v1.0.1 |
| Versión del manual | 1.0 |
| Fecha | 2 de diciembre de 2026 |
| Elaborado por | Mauricio |
| Revisado por | |

## Control de versiones

| Versión | Fecha | Cambios | Responsable |
| --- | --- | --- | --- |
| 1.0 | 2 de diciembre de 2026 | Versión inicial con los procedimientos, los mensajes del sistema y las capturas de pantalla. | Mauricio |

## Contenido

1. Introducción
2. Antes de empezar
3. Abrir la aplicación
4. Conozca la ventana principal
5. Administrar productos
6. Registrar unidades de mercancía
7. Consultar y exportar el código QR
8. Registrar una venta
9. Consultar el historial de ventas
10. Historial de precios
11. Mensajes del sistema
12. Solución de problemas
13. Glosario

---

## 1. Introducción

### 1.1 Propósito

Este manual explica cómo usar el Sistema 1 para dar de alta y editar productos, registrar unidades de mercancía, consultar y exportar sus códigos QR, registrar ventas y revisar el historial de ventas. También explica cómo se genera el historial de precios y describe los mensajes que la aplicación puede mostrar.

### 1.2 A quién va dirigido

Al administrador del almacén. No se necesitan conocimientos técnicos para el uso diario: basta con saber usar ventanas, pestañas, listas desplegables y botones. La sección 2 incluye datos de configuración que solo se usan al instalar o arrancar el sistema.

### 1.3 Qué puede y qué no puede hacer

| Puede | No puede |
| --- | --- |
| Crear productos y editar su nombre, descripción y precio. | Eliminar productos o unidades. |
| Registrar unidades de mercancía con su número de serie. | Cambiar el número de serie o el producto de una unidad ya registrada. |
| Ver el código QR de una unidad y guardarlo como PNG. | Deshacer una venta ya registrada. |
| Registrar la venta de una unidad a una tienda. | Dar de alta tiendas o usuarios desde la aplicación. |
| Consultar y filtrar el historial de ventas. | Consultar el historial de precios desde esta aplicación (sección 10). |

### 1.4 Convenciones de este manual

| Elemento | Cómo se ve | Para qué sirve |
| --- | --- | --- |
| Nombres en pantalla | **Negritas**, tal como aparecen en la aplicación, por ejemplo **Ver QR**. | Identificar pestañas, botones, campos y ventanas. |
| Mensajes del sistema | Texto entre comillas angulares, por ejemplo «Cargando productos…». | Reconocer lo que la aplicación escribe. |
| Nota | Recuadro que empieza con **Nota.** | Información complementaria. |
| Importante | Recuadro que empieza con **Importante.** | Algo que evita errores o pérdida de información. |

---

## 2. Antes de empezar

### 2.1 Requisitos

| Elemento | Detalle |
| --- | --- |
| Equipo | Computadora con pantalla. Para ejecutarlo fuera de Docker, Java 21 o superior. |
| Base de datos | MariaDB encendida con la base `almacenes_uady`. Con `docker compose up --build` se enciende junto con el Broker y el Sistema 1. |
| Broker | Encendido (puerto 5000 por defecto). El Sistema 1 se registra en él al arrancar para atender al Sistema 2. |
| Carpeta de códigos QR | Carpeta con permisos de escritura donde el sistema guarda los PNG (`QR_DIR`). |

### 2.2 Configuración

La aplicación lee su configuración de variables de entorno. Con Docker se toman del archivo `.env`; los valores por defecto están en `.env.example`.

| Variable | Para qué sirve | Valor por defecto | Condición |
| --- | --- | --- | --- |
| `DB_HOST` | Dirección de MariaDB. | | Obligatoria fuera de Docker. |
| `DB_PORT` | Puerto de MariaDB. | `3306` | Número entre 1 y 65535. |
| `DB_NAME` | Nombre de la base de datos. | `almacenes_uady` | No puede quedar vacía. |
| `DB_USER` | Usuario de MariaDB. | | Obligatoria fuera de Docker. |
| `DB_PASSWORD` | Contraseña de MariaDB. | | Obligatoria. |
| `BROKER_HOST` | Dirección del Broker. | | Usar `localhost` fuera de Docker. |
| `BROKER_PORT` | Puerto del Broker. | `5000` | Número entre 1 y 65535. |
| `SERVICE_HOST` | Dirección con la que el Broker localiza al Sistema 1. | | Usar `localhost` fuera de Docker. |
| `SERVICE_PORT` | Puerto en el que el Sistema 1 atiende al Broker. | `6000` | Número entre 1 y 65535. |
| `QR_DIR` | Carpeta donde se guardan los PNG de los códigos QR. | `/app/storage/qr` | Usar `storage/qr` fuera de Docker. |

> **Importante.** Si una variable obligatoria falta o tiene un valor no válido, el Sistema 1 no arranca (sección 3.3).

### 2.3 Lista de verificación previa

- MariaDB está encendida y acepta la contraseña configurada.
- El Broker está encendido, si el Sistema 2 va a registrar ventas.
- La carpeta de `QR_DIR` existe o puede crearse.
- Hay al menos una tienda y un usuario en la base de datos, si va a registrar ventas.

---

## 3. Abrir la aplicación

### 3.1 Procedimiento

1. Encienda el sistema con `docker compose up --build`, o ejecute `java -jar sistema-centralizado/target/sistema-centralizado.jar` con las variables de la sección 2.2.
2. Se abre la ventana **Inventario UADY - Administrador** con la pestaña **Productos** seleccionada.
3. Mientras se consultan los datos, la línea de estado muestra «Cargando productos…». Al terminar, la tabla muestra los productos registrados.

![Ventana principal lista para usarse](../imagenes/Figura%201.png)

_Figura 1. Ventana principal con la pestaña Productos cargada._

### 3.2 Qué ocurre al abrir

La aplicación se conecta a MariaDB, se registra en el Broker para atender las solicitudes del Sistema 2 y carga las tres pestañas en segundo plano, por lo que la ventana no se congela.

### 3.3 Si la aplicación no abre

| Qué ve | Causa | Qué hacer |
| --- | --- | --- |
| «Configuracion invalida del Sistema 1: …» en la consola. | Una variable del Sistema 1 (`BROKER_*`, `SERVICE_*` o `QR_DIR`) tiene un valor no válido. | Corrija la variable indicada y vuelva a arrancar. |
| «Configuracion invalida de MariaDB: …» en la consola. | Falta una variable `DB_*` obligatoria o tiene un valor no válido. | Corrija la variable indicada y vuelva a arrancar. |
| «[UI] Entorno sin pantalla: interfaz gráfica deshabilitada.» en la consola. | El sistema corre sin pantalla, por ejemplo dentro de Docker. | Es normal: el Sistema 1 sigue atendiendo al Sistema 2. Para usar la interfaz, ejecútelo en un equipo con pantalla. |

### 3.4 Si los datos no se cargan

Si la línea de estado muestra «No se pudieron cargar los productos.» y aparece una ventana **Error**, consulte la sección 11.

---

## 4. Conozca la ventana principal

La ventana se divide en tres pestañas. La figura 2 numera sus zonas comunes y la tabla siguiente explica cada una.

![Zonas de la ventana principal](../imagenes/Figura%202.png)

_Figura 2. Zonas de la ventana principal._

| N.º | Zona | Qué contiene | Para qué sirve |
| --- | --- | --- | --- |
| 1 | Pestañas | **Productos**, **Mercancía** y **Ventas**. **Ventas** contiene a su vez **Registrar venta** e **Historial**. | Cambiar de pantalla. |
| 2 | Barra superior | Búsqueda, filtros y botones de la pestaña. | Filtrar la tabla y ejecutar las acciones. |
| 3 | Tabla | Los registros de la pestaña. | Consultar los datos y elegir el registro sobre el que se actúa. |
| 4 | Línea de estado | Texto pequeño al pie, por ejemplo «3 productos» o «Cargando unidades…». | Indicar cuántos registros se ven y si la aplicación está trabajando. |

> **Nota.** Mientras una pestaña carga datos, sus botones se desactivan. Al terminar se activan solos. Cada cambio actualiza las demás pestañas que dependen de él: por ejemplo, registrar una unidad actualiza la columna **Unidades** de **Productos** y la lista de **Registrar venta**.

---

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

![Formulario Nuevo producto](../imagenes/Figura%203.png)

_Figura 3. Formulario **Nuevo producto** con los datos capturados._

**Paso 3. Guarde.** Pulse **Guardar**. La ventana se cierra y el producto aparece seleccionado en la tabla. Si un dato no es válido, el mensaje aparece en rojo debajo del campo y la ventana sigue abierta para corregirlo.

![Formulario con errores de validación](../imagenes/Figura%204.png)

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

---

## 6. Registrar unidades de mercancía

La pestaña **Mercancía** tiene arriba el formulario **Registrar unidad** y abajo la tabla de unidades con las columnas **Número de serie**, **Producto**, **Estado** («En almacén» o «Vendido») y **QR** («Generado» o «Pendiente»).

### 6.1 Procedimiento

**Paso 1. Elija el producto.** Abra la lista **Producto** del formulario y elija el producto de la unidad.

**Paso 2. Capture el número de serie.** Escanee o escriba el número de serie en el campo **Número de serie**.

**Paso 3. Registre.** Pulse **Registrar** o la tecla Enter. La unidad se guarda con estado «En almacén», se genera su código QR y la línea de estado muestra «Se registró <serie> (<producto>) en almacén.». La nueva unidad queda seleccionada en la tabla.

![Unidad registrada](../imagenes/Figura%205.png)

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

![Error de número de serie duplicado](../imagenes/Figura%206.png)

_Figura 6. Error por número de serie duplicado._

### 6.3 Filtrar las unidades

| Control | Qué hace |
| --- | --- |
| Lista **Producto** de la barra | Muestra solo las unidades del producto elegido, o **Todos**. |
| Lista **Estado** | Muestra **Todos**, **En almacén** o **Vendido**. |
| Campo **Buscar número de serie** | Filtra la tabla con cada tecla por parte del número de serie. |
| **Actualizar** | Vuelve a leer las unidades con los filtros actuales. |

La línea de estado indica cuántas unidades se ven, por ejemplo «2 unidades»; si además escribe en la búsqueda, muestra «X de Y unidades». Si ninguna coincide, muestra «No hay unidades con los filtros elegidos.» o «Ninguna unidad coincide con «…».».

![Unidades filtradas por estado](../imagenes/Figura%207.png)

_Figura 7. Unidades filtradas por producto y estado._

---

## 7. Consultar y exportar el código QR

Cada unidad tiene un código QR en PNG que identifica su número de serie y su producto.

### 7.1 Ver el código QR

1. En la pestaña **Mercancía**, seleccione la unidad. El botón **Ver QR** se activa.
2. Pulse **Ver QR** (o haga doble clic en la fila).
3. Se abre la ventana **Código QR - <serie>** con el nombre del producto, el **ID del producto**, el **Número de serie** y la imagen del código.
4. Pulse **Cerrar** para volver.

![Ventana del código QR](../imagenes/Figura%208.png)

_Figura 8. Ventana del código QR._

> **Nota.** Si la columna **QR** dice «Pendiente», el código se genera al pulsar **Ver QR** y la columna cambia a «Generado».

### 7.2 Guardar el código QR como PNG

1. En la ventana del código QR, pulse **Guardar PNG como...**.
2. Se abre **Guardar código QR como PNG**, que propone el nombre del archivo con el número de serie, por ejemplo `SN-UADY-0001.png`.
3. Elija la carpeta y pulse **Guardar** (**Save** si el equipo está en inglés; los botones de este cuadro siguen el idioma del sistema operativo).
4. Aparece el aviso «El código QR se guardó correctamente.».

![Cuadro para guardar el QR](../imagenes/Figura%209.png)

_Figura 9. Cuadro **Guardar código QR como PNG**._

![Confirmación de QR guardado](../imagenes/Figura%2010.png)

_Figura 10. Confirmación de QR guardado._

Casos especiales al guardar:

| Situación | Qué ocurre |
| --- | --- |
| Ya existe un archivo con ese nombre. | Se reemplaza sin preguntar. |
| Cancela el cuadro. | No se crea ningún archivo y regresa a la ventana del código QR. |
| La carpeta no permite escribir o no existe. | Aparece la ventana **Error al guardar** con «No se pudo guardar el código QR: <causa>». Elija otra carpeta. |

![Error al guardar el QR](../imagenes/Figura%2011.png)

_Figura 11. Error al guardar el QR en una carpeta sin permisos._

---

## 8. Registrar una venta

En la pestaña **Ventas**, la subpestaña **Registrar venta** muestra las unidades en almacén con las columnas **Número de serie**, **Producto** y **Estado**.

### 8.1 Procedimiento

**Paso 1. Seleccione la unidad.** Haga clic en su fila. Puede usar el campo **Buscar número de serie** para encontrarla.

**Paso 2. Elija la tienda.** Abra la lista **Tienda** y elija la tienda destino.

**Paso 3. Elija el usuario.** Abra la lista **Usuario** y elija a quien registra la venta.

**Paso 4. Registre.** Con los tres datos elegidos, el botón **Registrar venta** se activa. Púlselo.

![Venta lista para registrarse](../imagenes/Figura%2012.png)

_Figura 12. Unidad, tienda y usuario elegidos._

**Paso 5. Confirme.** Aparece la ventana **Confirmar** con «¿Registrar la venta de <serie> (<producto>) en <tienda> a nombre de <usuario>?». Pulse **Sí** para registrar o **No** para cancelar.

![Confirmación de la venta](../imagenes/Figura%2013.png)

_Figura 13. Ventana **Confirmar** de la venta._

### 8.2 Resultado

La línea de estado muestra «Venta registrada: <serie> en <tienda> (aaaa-mm-dd hh:mm).». La unidad desaparece de la lista, pasa a «Vendido» en **Mercancía** y aparece en **Historial**.

![Venta registrada](../imagenes/Figura%2014.png)

_Figura 14. Venta registrada y lista actualizada._

### 8.3 Cuando la venta no se registra

| Qué ve | Causa | Qué hacer |
| --- | --- | --- |
| «La mercancía ya fue vendida.» | Otro equipo vendió la unidad antes, por ejemplo desde el Sistema 2. | Pulse **Actualizar** y elija otra unidad. |
| «La mercancía no existe.», «La tienda no existe.» o «El usuario no existe.» | El dato se eliminó mientras se capturaba la venta. | Pulse **Actualizar** y repita la venta. |

> **Importante.** Una venta registrada no se puede deshacer desde la aplicación. Revise los datos de la ventana **Confirmar** antes de pulsar **Sí**.

---

## 9. Consultar el historial de ventas

La subpestaña **Historial** de **Ventas** muestra todas las ventas, de la más reciente a la más antigua, con las columnas **ID**, **Número de serie**, **Producto**, **Tienda**, **Usuario** y **Fecha** (aaaa-mm-dd hh:mm). Incluye las ventas registradas desde el Sistema 2.

### 9.1 Filtrar el historial

Los filtros se aplican al instante y se pueden combinar:

| Filtro | Qué hace |
| --- | --- |
| Campo **Número de serie** | Muestra las ventas cuyo número de serie contiene el texto. |
| Lista **Tienda** | Muestra solo las ventas de la tienda elegida, o **Todas**. |
| Lista **Producto** | Muestra solo las ventas del producto elegido, o **Todos**. |
| **Desde** / **Hasta** | Limitan el rango de fechas. Se escriben como `aaaa-mm-dd`. **Hasta** incluye todas las ventas de ese día. |

Si una fecha está mal escrita, la línea de estado muestra «Las fechas deben escribirse como aaaa-mm-dd, por ejemplo 2026-11-12.» y ese filtro se ignora hasta corregirla. Si ninguna venta coincide, la línea de estado muestra «Ninguna venta coincide con los filtros.».

![Historial filtrado](../imagenes/Figura%2015.png)

_Figura 15. Historial de ventas filtrado por rango de fechas._

![Fecha mal escrita en el filtro](../imagenes/Figura%2016.png)

_Figura 16. Aviso por fecha con formato incorrecto._

### 9.2 Abrir el QR de una venta

Seleccione una venta y pulse **Abrir QR** (o haga doble clic en la fila). Se abre la misma ventana de la sección 7, desde la que también puede guardar el PNG.

### 9.3 Actualizar el historial

Pulse **Actualizar** para ver las ventas registradas desde otros equipos.

---

## 10. Historial de precios

El historial de precios guarda los precios anteriores de un producto con la fecha de cada cambio. Pertenece al producto, no a la unidad.

### 10.1 Cómo se genera

Cada vez que edita un producto y cambia su precio (sección 5.3), el sistema guarda el precio anterior con la fecha y hora del cambio. No hay que hacer nada más.

### 10.2 Cómo se consulta

> **Importante.** En esta versión el Sistema 1 no tiene una pantalla para consultar el historial de precios. Se consulta desde el Sistema 2 con el botón **Ver historial de precios** (ver el *Manual del encargado de ventas*, sección 8), que muestra el precio actual y los precios anteriores del más antiguo al más reciente.

---

## 11. Mensajes del sistema

Los mensajes de error se muestran en una ventana **Error** con un texto en español; el detalle técnico solo se escribe en el registro de la aplicación. Si el mismo error aparece en varias pestañas a la vez, se muestra una sola ventana y cada pestaña lo indica en su línea de estado.

### 11.1 Mensajes de éxito e información

| Mensaje | Ventana o lugar | Cuándo aparece |
| --- | --- | --- |
| «Cargando productos…», «Cargando unidades…», «Cargando unidades disponibles…», «Cargando ventas…» | Línea de estado | Mientras se consultan los datos de la pestaña. |
| «Se registró <serie> (<producto>) en almacén.» | Línea de estado de **Mercancía** | Al registrar una unidad. |
| «Venta registrada: <serie> en <tienda> (<fecha>).» | Línea de estado de **Registrar venta** | Al registrar una venta. |
| «El código QR se guardó correctamente.» | Ventana **Código QR** | Al guardar el PNG. |
| «No hay productos registrados. Usa «Nuevo» para agregar uno.» | Línea de estado de **Productos** | El catálogo está vacío. |
| «No hay unidades registradas.» | Línea de estado de **Mercancía** | No hay unidades. |
| «No hay mercancías disponibles para vender.» | Línea de estado de **Registrar venta** | No hay unidades en almacén. |
| «Todavía no hay ventas registradas.» | Línea de estado de **Historial** | No hay ventas. |

### 11.2 Errores generales

| Qué ve | Causa | Qué hacer |
| --- | --- | --- |
| «No se pudo conectar con la base de datos. Verifica que esté en ejecución e inténtalo de nuevo.» | MariaDB está apagada o no se puede alcanzar. | Encienda MariaDB y pulse **Actualizar**. |
| «No se pudo guardar o leer la información. Inténtalo de nuevo; si persiste, consulta el registro.» | La base de datos rechazó la operación, por ejemplo por una contraseña incorrecta. | Reintente; si persiste, revise el registro y la configuración `DB_*`. |
| «Ocurrió un error inesperado. Consulta el registro para más detalles.» | Falla no prevista. | Revise el registro de la aplicación. |
| «No se pudo leer el código QR: <ruta>» | El PNG no se pudo leer de la carpeta `QR_DIR`. | Verifique los permisos de la carpeta y vuelva a pulsar **Ver QR**. |

### 11.3 Qué operación falló

La línea de estado indica qué carga falló:

| Mensaje | Operación |
| --- | --- |
| «No se pudieron cargar los productos.» | Carga de la pestaña **Productos**. |
| «No se pudieron cargar las unidades.» | Carga de la pestaña **Mercancía**. |
| «No se pudieron cargar los datos de ventas.» | Carga de **Registrar venta** (unidades, tiendas y usuarios). |
| «No se pudo cargar el historial de ventas.» | Carga de **Historial**. |

![Error de conexión con la base de datos](../imagenes/Figura%2017.png)

_Figura 17. Error al cargar los datos sin conexión con la base de datos._

---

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

---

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
