## 3. Abrir la aplicación

### 3.1 Procedimiento

1. Ejecute el Sistema 2 mediante el archivo ejecutable `.jar` o desde el entorno de desarrollo (IDE) configurado por el administrador.
2. Se abre la ventana **Módulo de Proveedor - Registro y Trazabilidad de Ventas**. Mientras se piden los datos al sistema central, el indicador de estado muestra «Cargando...» y los controles de acción permanecen deshabilitados.
3. Espere a que el indicador de estado cambie a «Listo». En ese momento la tabla muestra las unidades en almacén y las listas **Tienda Destino** y **Usuario Proveedor** ya tienen opciones.

![Ventana principal lista para usarse](Figura%200.png)

_Figura 1. Ventana principal cargada y lista para usarse._

### 3.2 Qué ocurre durante la carga

La aplicación consulta tres cosas al sistema central: las tiendas, los usuarios con rol Proveedor y las unidades en almacén. Lo hace en segundo plano, por lo que la ventana no se congela. Incluso con 1,000 unidades disponibles en inventario, la carga termina en menos de 2 a 3 segundos.

### 3.3 Si la aplicación no abre

Si alguna variable de configuración tiene un valor no válido (por ejemplo, `CLIENT_TIMEOUT_MS=-99`), aparece una ventana de error con el motivo y la aplicación se cierra. No intente repetirlo: avise al administrador y dígale lo que dice el mensaje.

![Aviso de configuración inválida al iniciar](Figura%20-%20Configuracion%20invalida.png)

_Figura 2. Aviso de configuración de red inválida al iniciar._

### 3.4 Si las listas no se cargan

Si el indicador de estado muestra «No se pudieron cargar las listas.» y aparece una ventana de advertencia, consulte la sección 10.

