# Plan de pruebas de caja negra del sistema completo

## 1. Alcance

Este plan verifica los requisitos no funcionales del ERS que abarcan todo el sistema, es decir, los
que no pertenecen a un solo componente:

* **RNF-02** concurrencia de 20 clientes, **RNF-09** patrón Broker, **RNF-11** contrato común,
  **RNF-12** MVC y `SwingWorker`, **RNF-13** configuración solo con variables de entorno.
* **RNF-22** cambio de host y puerto del Sistema 1 sin reiniciar el Sistema 2, **RNF-24** pruebas y
  Javadoc sin fallos, **RNF-25** despliegue en Windows 11 y Ubuntu 22.04, **RNF-35** orden de
  arranque y **RNF-37** idioma español.

Los casos usan los identificadores **CP-100 a CP-119** (20 casos, dos por requisito). Los casos de
cada componente están en los planes del Sistema 1 (CP-01 a CP-39), del Sistema 2 (CP-40 a CP-69) y
del Broker (CP-70 a CP-99). La sección 7 relaciona cada funcionalidad del alcance de la propuesta
con los casos que la prueban de punta a punta.

## 2. Entorno de ejecución

| Elemento | Valor |
|---|---|
| Versión probada | `1.0.0-SNAPSHOT`, commit `819affd` (rama `dev/adrian`, que integra `release/1.0.1` y `dev/gioser`) |
| Fecha de ejecución | 2026-12-02 |
| Sistema operativo | CachyOS Linux (amd64) con escritorio KDE |
| Java | OpenJDK 21.0.13.1 |
| Maven | 3.10.0 |
| Docker | Engine 29.10.0, Compose 5.8.0 |
| Pila de prueba | MariaDB 11.4 + Broker + Sistema 1 construidos desde el código (`sistema-compose.yml` y `docker-compose.yml`) |

## 3. Cómo reproducir la ejecución

| Comando | Qué verifica | Requiere |
|---|---|---|
| `mvn test` | Suite de los cuatro módulos, incluidas las pruebas estáticas y de interfaz de este plan (CP-102, CP-104 a CP-108, CP-116 y CP-118) | JDK 21 |
| `mvn install -DskipTests` y luego `mvn -Pdocker test` | Pruebas de punta a punta con la pila real (CP-100, CP-101, CP-103, CP-109 a CP-111, CP-117 y CP-119) | Docker en ejecución |
| `mvn -pl sistema-centralizado test`, `mvn -pl broker test`, `mvn -pl sistema-cliente test` | Criterio de RNF-24 (CP-112) | JDK 21 |
| `mvn -pl <módulo> javadoc:javadoc -Ddoclint=all` | Javadoc sin advertencias en cada módulo (CP-113) | JDK 21 |
| `mvn site site:stage -DskipTests` | Javadoc HTML de los cuatro módulos en `target/staging/` (CP-113) | JDK 21, `mvn install` previo |
| Pasos del README en un clon limpio: `cp .env.example .env`, `mvn clean package`, `docker compose up --build`, `java -jar sistema-cliente/target/sistema-cliente.jar` | Despliegue y venta de punta a punta (CP-114, CP-115) | Docker, JDK 21, puertos 3306, 5000 y 6000 libres |

Las pruebas de punta a punta crean una pila con nombre de proyecto aleatorio, sin puertos fijos
del host y con contraseñas generadas en cada ejecución, así que no interfieren con la pila local.
Usan el código real del Sistema 2 (`RegistroVentaController`, `VentaService` y `ClienteTCP`),
configurado solo con la dirección del Broker. Para que el caso de RNF-13 tenga sentido, la pila de
prueba usa puertos distintos de los por defecto (Broker 5100 y Sistema 1 6100), definidos solo con
variables de entorno.

## 4. Casos de prueba

| ID | Requisito | Precondición | Entrada | Resultado esperado | Resultado obtenido | Estado | Fecha | Versión |
|---|---|---|---|---|---|---|---|---|
| CP-100 | RNF-02 | Pila completa con el seed; pools de 16 hilos en el Broker y en el Sistema 1 | **Límite:** 20 clientes del Sistema 2, cada uno con su propia conexión, salen al mismo tiempo (barrera): 10 piden `obtenerQr` de SN-UADY-0001 a 0010 y 10 piden `listarPreciosProducto` de los productos 1 a 5 | Las 20 solicitudes terminan sin error y cada cliente recibe el QR o el historial que pidió (número de serie o id de producto iguales a los de su solicitud); 4 conexiones esperan turno en el pool y no se rechazan | 20 de 20 respuestas correctas, cada una con la unidad o el producto de su solicitud; 20 líneas `EXITO` en la bitácora del Broker; duración total 1.1 s | Aprobado | 2026-12-02 | `819affd` |
| CP-101 | RNF-02, RF-18 | Pila completa; unidades SN-UADY-0001, 0003, 0005, 0006 y 0007 en almacén | **Límite:** 20 clientes simultáneos intentan vender esas 5 unidades (4 clientes por unidad) | Cada unidad se vende exactamente una vez; los otros 15 clientes reciben `PARAMETROS_INVALIDOS` «La mercancía ya fue vendida», no un error de comunicación | 5 ventas (una por unidad) y 15 rechazos «La mercancía ya fue vendida»; ningún TIMEOUT ni ERROR_INTERNO; solo SN-UADY-0009 quedó disponible | Aprobado | 2026-12-02 | `819affd` |
| CP-102 | RNF-09 | Código fuente y `pom.xml` de los módulos | **Normal:** revisar dependencias, importaciones y sockets de salida | Ningún componente depende de otro, solo de `common`; el Sistema 2 no importa clases del Sistema 1 ni conoce su host, puerto o variables (`SERVICE_*`); en el Sistema 2 solo `ConexionTCP` abre sockets (hacia el Broker) y en el Sistema 1 solo `RegistradorBroker` | Sin dependencias entre componentes en producción (la única es de alcance `test`: la prueba de integración del Sistema 1 levanta un Broker real); sin referencias cruzadas; un solo punto de salida por sistema, ambos hacia el Broker | Aprobado | 2026-12-02 | `819affd` |
| CP-103 | RNF-09 | Pila completa; el Sistema 1 no publica puertos en el host | **Normal:** el Sistema 2, configurado solo con `BROKER_HOST` y `BROKER_PORT`, carga tiendas, usuarios e inventario | El Sistema 2 obtiene los datos sin conocer al Sistema 1; la bitácora del Broker muestra cada operación enrutada a `sistema-centralizado:6100` | 3 tiendas, 2 usuarios proveedores y 6 unidades en almacén; las tres operaciones aparecen en la bitácora con destino `sistema-centralizado:6100` y resultado `EXITO` | Aprobado | 2026-12-02 | `819affd` |
| CP-104 | RNF-11 | Código fuente de `broker`, `sistema-centralizado` y `sistema-cliente` | **Normal:** buscar el uso de `Solicitud`, `Respuesta`, `CodigoError`, `Servicios`, `Operaciones` y `GsonFactory` | Los tres componentes importan las seis clases de `common` | Los tres módulos importan las seis clases | Aprobado | 2026-12-02 | `819affd` |
| CP-105 | RNF-11 | Código fuente de los tres componentes | **Error:** buscar copias del contrato: clases con los mismos nombres, `new Gson()` o `new GsonBuilder()` propios y los nombres de servicios y operaciones escritos como texto | Ninguna copia: todos usan las clases y constantes de `common` | Sin clases duplicadas, sin instancias propias de Gson y sin literales de servicios u operaciones. `"broker"` solo aparece como etiqueta de destino de la bitácora (RF-55) | Aprobado | 2026-12-02 | `819affd` |
| CP-106 | RNF-12 | Código fuente del Sistema 1 y del Sistema 2 | **Normal:** revisar paquetes y dependencias de la vista | El Sistema 1 tiene `model`, `controller`, `view`, `service`, `repository` y `network`; el Sistema 2 tiene `model`, `controller`, `view` y `network`; ninguna vista importa red, repositorios, JDBC ni el contrato JSON, ni abre sockets o ejecuta SQL; `SwingWorker` se usa desde un único punto por sistema y los controladores lanzan su trabajo con él | Estructura completa en ambos sistemas; las vistas solo reciben objetos de datos (la del Sistema 1 únicamente clasifica excepciones para traducir mensajes); `SwingWorker` solo en `TareaAsync` (Sistema 1) y `EjecutorAsincrono` (Sistema 2), usados por todos los controladores | Aprobado | 2026-12-02 | `819affd` |
| CP-107 | RNF-12 | Controlador y `EjecutorAsincrono` reales del Sistema 2; red simulada que tarda 300 ms | **Normal:** desde el hilo de la interfaz (EDT), pulsar «Actualizar listas» y «Registrar venta» | Las 4 llamadas de red corren fuera del EDT; la vista solo se actualiza en el EDT; cada clic regresa en menos de 300 ms | Las 4 llamadas corrieron en hilos de `SwingWorker`; ninguna actualización de la vista fuera del EDT; los clics no bloquearon el EDT | Aprobado | 2026-12-02 | `819affd` |
| CP-108 | RNF-13 | Código fuente, `.env.example` y `docker-compose.yml` | **Normal:** buscar la lectura de configuración, hosts y puertos escritos en el código, y comparar las variables que leen los sistemas con las documentadas | `System.getenv` solo en las clases de configuración y en el `Main` del Sistema 1; ningún socket con host o puerto literal; cada variable está en `.env.example` y `docker-compose.yml` la pasa | 1.ª ejecución: `CLIENT_TIMEOUT_MS` (Sistema 2) no estaba en `.env.example` ni en `docker-compose.yml`. Tras la corrección: todas las variables documentadas y pasadas | Aprobado | 2026-12-02 | `819affd` |
| CP-109 | RNF-13 | Pila de prueba con Broker en 5100 y Sistema 1 en 6100, definidos solo con variables | **Normal:** arrancar la pila y consultar desde el Sistema 2 | Sin cambiar código, el Broker escucha en 5100, el Sistema 1 se registra como `sistema-centralizado:6100` y el Sistema 2 recibe sus datos | «Broker iniciado en el puerto 5100 con pool de 16 hilos»; registro con destino `sistema-centralizado:6100`; consultas exitosas | Aprobado | 2026-12-02 | `819affd` |
| CP-110 | RNF-22 | Sistema 2 abierto desde el inicio de la prueba; Sistema 1 en `sistema-centralizado:6100` | **Normal:** detener el Sistema 1, arrancarlo de nuevo con otro host y otro puerto (`stiu-sistema1-movido-…:6200`), esperar su registro y registrar la venta de SN-UADY-0009 desde la misma instancia del Sistema 2 | El Broker sustituye la ubicación del proveedor; la venta se registra sin reiniciar ni reconfigurar el Sistema 2 | El Broker anotó `registrar gestorTiendas -> stiu-sistema1-movido-…:6200`; la vista mostró «Venta registrada con éxito» con SN-UADY-0009; la venta se enrutó a la nueva ubicación. Repetido a mano con `docker-compose.yml`: un mismo proceso del Sistema 2 vendió SN-UADY-0003 después de que el Sistema 1 pasó de `sistema-centralizado:6000` a `s1-movido:6300` | Aprobado | 2026-12-02 | `819affd` |
| CP-111 | RNF-22, RNF-37 | Sistema 2 abierto; Sistema 1 detenido y aún sin volver a registrarse | **Error:** pulsar «Actualizar listas» | El Sistema 2 no se cierra; muestra un aviso en español con la opción de reintentar, sin JSON ni trazas | Diálogo de reintento con «No se pudieron cargar las listas.» y el detalle «El sistema central no respondió a tiempo (error E005)…»; la misma ventana registró la venta del CP-110 | Aprobado | 2026-12-02 | `819affd` |
| CP-112 | RNF-24 | Código de la versión probada | **Normal:** `mvn -pl sistema-centralizado test`, `mvn -pl broker test`, `mvn -pl sistema-cliente test` | Los tres terminan con 0 fallos y 0 errores | Sistema 1: 281 pruebas; Broker: 138; Sistema 2: 88; todas con 0 fallos y 0 errores (common: 16, 0 fallos) | Aprobado | 2026-12-02 | `819affd` |
| CP-113 | RNF-24 | Código de la versión probada | **Normal:** `mvn -pl <módulo> javadoc:javadoc -Ddoclint=all` en los cuatro módulos y `mvn site site:stage` | Ninguna advertencia de Javadoc; el sitio contiene el Javadoc conjunto y el de cada módulo | 1.ª ejecución: una advertencia «no comment» en el campo serializado `unidades` de `Modelo` (Sistema 2). Tras la corrección: 0 advertencias en los cuatro módulos; el sitio se generó sin advertencias, con `apidocs/` conjunto y uno por módulo | Aprobado | 2026-12-02 | `819affd` |
| CP-114 | RNF-25 | Clon limpio del repositorio, solo con Docker y JDK 21 | **Normal:** seguir el README (`cp .env.example .env` con contraseñas, `mvn clean package`, `docker compose up --build`) y registrar una venta desde el Sistema 2 | La pila arranca sin tocar el código ni ajustes manuales fuera del README, y la venta se registra en Windows 11 y en Ubuntu 22.04 | **Linux (CachyOS), Windows 11 y Ubuntu 22.04:** en los tres la pila arrancó siguiendo solo el README y el Sistema 2 vendió SN-UADY-0001; la segunda venta recibió «La mercancía ya fue vendida» | Aprobado | 2026-12-02 | `f8b3527` |
| CP-115 | RNF-25 | MariaDB y Broker del clon en ejecución | **Normal:** abrir con Java 21 la interfaz del Sistema 2 (`java -jar sistema-cliente.jar`) y la del Sistema 1 (`java -jar sistema-centralizado.jar` con las variables `DB_*` y de servicio) | Ambas interfaces abren, cargan datos y se conectan en Windows 11 y en Ubuntu 22.04 | **Linux (CachyOS), OpenJDK 21.0.13.1; Windows 11 y Ubuntu 22.04, Oracle JDK 21.0.12.1:** en los tres, el Sistema 2 abrió y cargó tiendas, usuarios e inventario a través del Broker, y el Sistema 1 abrió su interfaz y se registró en el Broker | Aprobado | 2026-12-02 | `f8b3527` |
| CP-116 | RNF-35 | `docker-compose.yml` | **Normal:** revisar `depends_on` y `healthcheck` de cada servicio | MariaDB no depende de nadie; el Broker espera a que MariaDB esté sana; el Sistema 1 espera a MariaDB y al Broker; MariaDB y el Broker tienen healthcheck | 1.ª ejecución: el Broker no tenía `depends_on`, así que arrancaba junto con MariaDB. Tras la corrección: cadena MariaDB → Broker → Sistema 1 con `service_healthy` | Aprobado | 2026-12-02 | `819affd` |
| CP-117 | RNF-35 | Pila levantada con `docker compose up` | **Normal:** comparar la hora de inicio (`StartedAt`) de cada contenedor | MariaDB arranca primero, luego el Broker y al final el Sistema 1, que se registra al primer intento | 1.ª ejecución (clon de `b1abf83`): el Broker arrancó 0.24 s **antes** que MariaDB. Tras la corrección: MariaDB 19:41:59, Broker 19:42:14 (cuando MariaDB ya estaba sana) y Sistema 1 19:42:19, registrado al primer intento; mismo orden en la pila de prueba automatizada | Aprobado | 2026-12-02 | `819affd` |
| CP-118 | RNF-37 | Contrato común y traductor de errores del Sistema 2 | **Normal:** revisar el mensaje por defecto de cada `CodigoError`, el título y el mensaje que ve el encargado para cada código y cada fallo de red, y los textos de estado de la interfaz | Todos en español, sin palabras en inglés | Los 7 códigos, los 4 tipos de fallo de red y los 5 textos de estado están en español | Aprobado | 2026-12-02 | `819affd` |
| CP-119 | RNF-37 | Pila completa | **Error:** vender una unidad vendida, pedir el historial del producto 999, llamar a un servicio inexistente y llamar a un proveedor registrado en un puerto cerrado; después, revisar la bitácora del Broker | Los mensajes al encargado y todas las líneas de la bitácora están en español | 1.ª ejecución (`b1abf83`): con el proveedor en un puerto cerrado, el encargado veía «Detalle: Error de comunicacion con el proveedor: Connection refused (connect failed)» y la bitácora repetía el texto en inglés. Tras la corrección: «…el proveedor rechazo la conexion» y ninguna línea de la bitácora con texto en inglés | Aprobado | 2026-12-02 | `819affd` |

## 5. Evidencia por caso

| Caso | Pruebas automatizadas o verificación que lo ejecutan |
|---|---|
| CP-100 | `SistemaCompletoDockerTest.veinteClientesSimultaneosConsultan` |
| CP-101 | `SistemaCompletoDockerTest.veinteClientesSimultaneosVenden` |
| CP-102 | `SistemaCompletoArquitecturaTest.clienteYProveedorNoSeConocen` |
| CP-103 | `SistemaCompletoDockerTest.elSistema2SoloConoceAlBroker` |
| CP-104 | `SistemaCompletoArquitecturaTest.losTresComponentesUsanElContratoDeCommon` |
| CP-105 | `SistemaCompletoArquitecturaTest.nadieDuplicaElContrato` |
| CP-106 | `SistemaCompletoArquitecturaTest.capasMvcSeparadas` |
| CP-107 | `RedFueraDelHiloDeInterfazTest.lasLlamadasDeRedCorrenFueraDelHiloDeInterfaz` |
| CP-108 | `SistemaCompletoArquitecturaTest.configuracionSoloConVariablesDeEntorno` |
| CP-109 | `SistemaCompletoDockerTest.elSistema2SoloConoceAlBroker` (puertos 5100 y 6100 de `sistema-compose.yml`) |
| CP-110 | `SistemaCompletoDockerTest.elSistema1CambiaDeHostYPuertoSinReiniciarElSistema2` + repetición manual con `docker-compose.yml` |
| CP-111 | `SistemaCompletoDockerTest.conElSistema1DetenidoElSistema2AvisaYSigueAbierto` |
| CP-112 | `mvn -pl sistema-centralizado test`, `mvn -pl broker test`, `mvn -pl sistema-cliente test` |
| CP-113 | `mvn -pl <módulo> javadoc:javadoc -Ddoclint=all` (4 módulos), `mvn site site:stage -DskipTests` |
| CP-114 | Pasos del README en un clon limpio + venta desde las clases de red del Sistema 2 |
| CP-115 | `java -jar` de ambas interfaces con JDK 21 contra la pila del clon |
| CP-116 | `SistemaCompletoArquitecturaTest.ordenDeArranqueEnDockerCompose` |
| CP-117 | `SistemaCompletoDockerTest.ordenDeArranque` + `docker inspect` de la pila de `docker-compose.yml` |
| CP-118 | `SistemaCompletoArquitecturaTest.mensajesEnEspanol` |
| CP-119 | `SistemaCompletoDockerTest.erroresYBitacoraEnEspanol`, `EnrutadorTest.losFallosDeRedDeLaJdkSeInformanEnEspanol` |

Las clases `SistemaCompletoArquitecturaTest`, `RedFueraDelHiloDeInterfazTest` y
`SistemaCompletoDockerTest` están en `sistema-cliente/src/test/java/mx/uady/inventario/cliente/sistema/`.
Las dos primeras solo leen archivos del repositorio o usan dobles de prueba, así que no agregan
dependencias entre módulos.

## 6. Defectos y observaciones

### 6.1 CP-116 y CP-117: el Broker arrancaba al mismo tiempo que MariaDB (RNF-35)

| Ejecución | Versión | Resultado |
|---|---|---|
| 1.ª (2026-12-02) | `b1abf83` | **Fallido.** En `docker-compose.yml`, el Sistema 1 esperaba a MariaDB y al Broker, pero el Broker no esperaba a MariaDB. En el clon limpio el Broker arrancó 0.24 s antes que MariaDB. |
| Final (2026-12-02) | `819affd` | **Aprobado.** MariaDB → Broker (cuando MariaDB está sana) → Sistema 1. |

* **Corrección:** commit `653bfb6`. Se agregó `depends_on: mariadb: condition: service_healthy` al Broker. El Broker sigue sin usar la base de datos (RNF-10); solo espera para respetar el orden.
* **Impacto:** ninguno en el funcionamiento, porque el Broker no usa la base de datos, pero el orden no cumplía el requisito.

### 6.2 CP-119: mensajes de red en inglés en la bitácora y en la interfaz (RNF-37)

| Ejecución | Versión | Resultado |
|---|---|---|
| 1.ª (2026-12-02) | `b1abf83` | **Fallido.** Si el proveedor registrado rechazaba la conexión (puerto cerrado), el Broker respondía «Error de comunicacion con el proveedor: Connection refused (connect failed)». Esa línea quedaba en la bitácora y el Sistema 2 la mostraba al encargado como «Detalle: …». |
| Final (2026-12-02) | `819affd` | **Aprobado.** «Error de comunicacion con el proveedor: el proveedor rechazo la conexion». |

* **Causa:** `Enrutador.mensajeDe()` concatenaba `getMessage()` de la excepción de la JDK, que siempre viene en inglés.
* **Corrección:** commit `03644a4`. El detalle se traduce según el tipo de excepción (`ConnectException`, `NoRouteToHostException`, `UnknownHostException`, `SocketException`, JSON inválido u otro fallo); solo se conserva el mensaje de las `IOException` propias de `ConectorProveedor`, que ya está en español.

### 6.3 CP-108: `CLIENT_TIMEOUT_MS` sin documentar (RNF-13)

El Sistema 2 lee `CLIENT_TIMEOUT_MS` (RF-40, RNF-05), pero la variable no estaba en `.env.example`
ni en el servicio `sistema-cliente` de `docker-compose.yml`, aunque el README dice que todas las
variables están explicadas ahí. Se agregó en el commit `653bfb6`.

### 6.4 CP-113: advertencia de Javadoc en el Sistema 2 (RNF-24)

`mvn -pl sistema-cliente javadoc:javadoc -Ddoclint=all` reportaba «no comment» en el campo
`unidades` de `Modelo`, que forma parte de su forma serializada (`AbstractTableModel` es
`Serializable`). No es una clase ni un método público sin documentar, pero se documentó para
dejar el Javadoc sin advertencias (commit `7bc9e07`).

### 6.5 Configuraciones de ejecución del IDE con JDK 17

`.run/broker.run.xml` y `.run/sistema-cliente.run.xml` fijaban un JRE 17, aunque el código se
compila para Java 21 y el README pide JDK 21: al ejecutarlos desde el IDE fallaría con
`UnsupportedClassVersionError`. Se cambiaron a 21 (commit `5ad643d`), igual que el del Sistema 1.

### 6.6 Observaciones sin cambio en el código

* **RNF-25 (CP-114, CP-115):** además de Linux (CachyOS), se ejecutaron el 2026-12-02 con la
  versión `f8b3527` en Windows 11 y en Ubuntu 22.04 (Oracle JDK 21.0.12.1), en un clon limpio y
  siguiendo solo los pasos del README. En los tres sistemas la pila arrancó, ambas interfaces
  cargaron datos y el Sistema 2 registró una venta.
* **RNF-13:** tres tiempos son constantes del código y no variables: el cierre por inactividad de 5 s del Sistema 1 y del Broker (fijado por RNF-17) y el tiempo de conexión de 5 s del registro del Sistema 1 en el Broker. Se consideran valores del requisito, no parámetros de despliegue.
* **RNF-37:** al abrir la interfaz del Sistema 1 fuera de Docker, una biblioteca de terceros escribe tres líneas `SLF4J: …` en inglés en la consola. No forman parte de la bitácora ni de la interfaz.
* **Sistema 1 fuera de Docker:** `DB_USER` es obligatoria (en Docker la pone `docker-compose.yml`). El README lo indica para `java -jar`.

## 7. Cobertura del alcance de la propuesta

| Funcionalidad del alcance | Casos de punta a punta o de integración que la prueban |
|---|---|
| Sistema 1: gestión de catálogo y precios con historial | CP-01 a CP-07 (contra MariaDB real) |
| Sistema 1: unidades por número de serie, estados y QR con vista previa y exportación | CP-08 a CP-16, CP-39 |
| Sistema 1: catálogo de tiendas y encargados cargados en la base de datos | CP-17, CP-33 |
| Sistema 1: consultas de inventario, historial de precios e historial de ventas | CP-06, CP-07, CP-12, CP-18, CP-19 |
| Sistema 1: servicios remotos con venta transaccional | CP-21 a CP-30, CP-34, CP-101 |
| Broker: registro dinámico (alta, actualización y baja) | CP-70 a CP-75, CP-110, CP-119 |
| Broker: enrutamiento por nombre de servicio | CP-76, CP-103, CP-110 |
| Broker: concurrencia con pool de hilos | CP-89, CP-100, CP-101 |
| Broker: errores estandarizados E001 a E005 y E999 | CP-79 a CP-84, CP-119 |
| Broker: tiempos límite e intentos limitados | CP-84 a CP-88, CP-111 |
| Broker: bitácora de cada solicitud | CP-90, CP-91, CP-119 |
| Sistema 2: consulta de tiendas, usuarios e inventario con filtros | CP-40, CP-43 a CP-46, CP-103 |
| Sistema 2: registro de una venta vinculada a unidad, tienda y usuario | CP-50, CP-51, CP-101, CP-110 |
| Sistema 2: visualización del QR | CP-53 a CP-57, CP-100 |
| Sistema 2: historial de precios de un producto | CP-58, CP-100 |
| Sistema 2: errores en mensajes comprensibles | CP-42, CP-59 a CP-61, CP-69, CP-111, CP-119 |

Todas las funcionalidades del alcance tienen al menos un caso aprobado; no hay faltantes que
justificar.

## 8. Resumen

| Concepto | Valor |
|---|---|
| Casos diseñados | 20 (`CP-100` a `CP-119`) |
| Aprobados en la 1.ª ejecución | 13 |
| Fallidos en la 1.ª ejecución | 5 (`CP-108`, `CP-113`, `CP-116`, `CP-117` y `CP-119`; corregidos y aprobados en la versión final) |
| Pendientes | 0 (`CP-114` y `CP-115` se completaron en Windows 11 y Ubuntu 22.04 el 2026-12-02) |
| Aprobados en la versión final (`819affd`; `f8b3527` para CP-114 y CP-115) | 20 de 20 |
| Pruebas automatizadas (`mvn test`) | common 16, Broker 138, Sistema 1 281, Sistema 2 88: 523 pruebas, 0 fallos, 0 errores |
| Pruebas con Docker (`mvn -Pdocker test`) | Sistema 1: 1 (RNF-36); Sistema 2: 7 (este plan); 0 fallos, 0 errores |
| Advertencias de Javadoc (`-Ddoclint=all`) | 0 en los cuatro módulos |
