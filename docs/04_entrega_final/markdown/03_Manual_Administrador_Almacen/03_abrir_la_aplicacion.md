## 3. Abrir la aplicación

### 3.1 Procedimiento

1. Encienda el sistema con `docker compose up --build`, o ejecute `java -jar sistema-centralizado/target/sistema-centralizado.jar` con las variables de la sección 2.2.
2. Se abre la ventana **Inventario UADY - Administrador** con la pestaña **Productos** seleccionada.
3. Mientras se consultan los datos, la línea de estado muestra «Cargando productos…». Al terminar, la tabla muestra los productos registrados.

![Ventana principal lista para usarse](Figura%201.png)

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

