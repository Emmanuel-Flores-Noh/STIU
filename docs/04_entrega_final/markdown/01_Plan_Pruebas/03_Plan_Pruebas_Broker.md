# Plan de pruebas de caja negra del Broker

## 1. Alcance

Este plan verifica el módulo **Broker** (`broker`, intermediario distribuido TCP) contra los
requisitos establecidos en el ERS:

* **Funcionales:** RF-41 a RF-58.
* **No funcionales:** RNF-03, RNF-04, RNF-10, RNF-19, RNF-20, RNF-28 y RNF-31.

Los casos utilizan los identificadores oficiales **CP-70 a CP-99** (30 casos en total). Cada caso
indica si ejercita valores normales, valores límite o condiciones de error, cubriendo
explícitamente el registro dinámico (RF-41 a RF-43), el enrutamiento (RF-45), los códigos de error
E001 a E005 y E999 (RF-47 a RF-49, RF-50, RF-52 y RF-53) y la resiliencia (RF-50 a RF-52).

## 2. Entorno de ejecución

| Elemento | Valor |
|---|---|
| Versión probada | `1.0.0-SNAPSHOT`, commit `4aab386` (rama `dev/juan`, sincronizada desde `release/1.0.1`) |
| Fecha de ejecución | 2026-12-01 |
| Sistema operativo | Windows 11 (amd64) |
| Java | JDK 24.0.2 (código compilado para Java 21) |
| Maven | 3.9.11 |
| Docker | Engine 29.9.2 (medición complementaria de RNF-03 y RNF-04 contra MariaDB 11.4 + Sistema 1 + Broker) |

## 3. Cómo reproducir la ejecución

Cada caso se ejecuta mediante pruebas automatizadas de JUnit 5 que ejercitan el Broker por socket
TCP y validan sus respuestas JSON y bitácora frente al ERS. La sección 5 detalla qué clase y
método ejecuta cada caso.

| Comando | Qué verifica | Requiere |
|---|---|---|
| `mvn -pl broker test` | Pruebas unitarias, de caja negra TCP, arquitectura (RNF-10) y rendimiento local (RNF-03, RNF-04) | JDK 21 o superior |
| `mvn test` | Suite completa de los cuatro módulos (`common`, `broker`, `sistema-centralizado`, `sistema-cliente`) | JDK 21 o superior |
| `mvn -pl broker javadoc:javadoc` | Generación de Javadoc del módulo `broker` sin advertencias | JDK 21 o superior |
| `mvn -pl broker dependency:tree` | Ausencia de `mariadb-java-client` y acoplamientos a otros sistemas (RNF-10) | Maven |
| `docker compose --env-file .env.example up -d --build mariadb broker sistema-centralizado` | Pila completa para la medición complementaria de RNF-03 y RNF-04 contra Sistema 1 real | Docker en ejecución |

## 4. Casos de prueba

| ID | Requisito | Precondición | Entrada | Resultado esperado | Resultado obtenido | Estado | Fecha | Versión |
|---|---|---|---|---|---|---|---|---|
| CP-70 | RF-41 | Broker iniciado con registro vacío | **Normal:** `broker.registrarProveedor` con `{servicio:"inventario", host:"127.0.0.1", puerto:6000}`; luego nuevo registro del mismo servicio con otro puerto | Respuesta `EXITO` («Proveedor registrado»); el segundo registro sustituye al anterior y queda disponible de inmediato | Ambas respondieron `EXITO` («Proveedor registrado») y el registro conservó el nuevo host/puerto disponible | Aprobado | 2026-12-01 | `4aab386` |
| CP-71 | RF-41 | Broker iniciado | **Límite:** `broker.registrarProveedor` con puertos límite `1` y `65535` | Ambos registros responden `EXITO` y quedan registrados | Ambos puertos límite respondieron `EXITO` («Proveedor registrado») | Aprobado | 2026-12-01 | `4aab386` |
| CP-72 | RF-41, RF-47 | Broker iniciado | **Error (E003):** `broker.registrarProveedor` con servicio ausente/vacío, host vacío, puerto `0`, `-1`, `65536`, puerto `"abc"` o sin objeto `parametros` | Respuesta `PARAMETROS_INVALIDOS` (E003) conservando `idSolicitud`; el registro no cambia | Todos devolvieron `PARAMETROS_INVALIDOS` con el `idSolicitud` original y el registro permaneció intacto | Aprobado | 2026-12-01 | `4aab386` |
| CP-73 | RF-42 | Servicio registrado (uno activo y otro marcado como no disponible tras fallos) | **Normal:** `broker.actualizarProveedor` con nuevo host/puerto. **Límite:** actualizar proveedor no disponible. **Error (E004/E003):** actualizar servicio no registrado o con datos inválidos | Normal/Límite: `EXITO` («Proveedor modificado») y disponible de inmediato. Error: `PROVEEDOR_NO_REGISTRADO` (E004) sin agregarlo, o `PARAMETROS_INVALIDOS` (E003) | Normal y límite respondieron «Proveedor modificado» y reactivaron al proveedor; no registrado devolvió `PROVEEDOR_NO_REGISTRADO` sin agregarlo; datos inválidos devolvieron `PARAMETROS_INVALIDOS` | Aprobado | 2026-12-01 | `4aab386` |
| CP-74 | RF-43 | Dos servicios registrados en el Broker | **Normal:** `broker.removerProveedor` indicando solo `servicio` y luego consultar ese servicio. **Error (E004/E003):** remover servicio no registrado o sin parámetro `servicio` | Normal: `EXITO` («Proveedor eliminado»), el otro servicio sigue activo y las consultas al eliminado devuelven `SERVICIO_DESCONOCIDO`. Error: `PROVEEDOR_NO_REGISTRADO` (E004) o `PARAMETROS_INVALIDOS` (E003) | Eliminó el servicio con «Proveedor eliminado» sin afectar al resto y devolvió `SERVICIO_DESCONOCIDO` después; no registrado devolvió `PROVEEDOR_NO_REGISTRADO` y sin `servicio` devolvió `PARAMETROS_INVALIDOS` | Aprobado | 2026-12-01 | `4aab386` |
| CP-75 | RF-44 | Ninguna | **Normal:** iniciar el Broker, registrar `gestorTiendas`, detener el Broker, iniciar una nueva instancia y consultar `gestorTiendas.listarTiendas` | Arranca con registro vacío; tras reiniciar no existen registros previos y la consulta responde `SERVICIO_DESCONOCIDO` | La primera instancia arrancó vacía; tras reiniciar, el mapa estaba vacío y la consulta devolvió `SERVICIO_DESCONOCIDO` | Aprobado | 2026-12-01 | `4aab386` |
| CP-76 | RF-45 | Proveedor TCP activo registrado para `inventario` | **Normal:** enviar solicitud válida `inventario.listarInventario` por TCP | El Broker localiza al proveedor, reenvía la solicitud y entrega la respuesta `EXITO` sin modificar ni exponer host/puerto | Devolvió la respuesta exacta del proveedor con el mismo `idSolicitud` y sin datos de host o puerto | Aprobado | 2026-12-01 | `4aab386` |
| CP-77 | RF-45, RF-51 | Proveedor registrado con 2 reintentos configurados | **Límite:** proveedor responde error de negocio válido (`PARAMETROS_INVALIDOS`, «La mercancía ya fue vendida») | El error se entrega tal cual al cliente en 1 solo intento (sin reintentar) y limpia fallos previos | El cliente recibió exactamente `PARAMETROS_INVALIDOS` en 1 intento sin reintentos | Aprobado | 2026-12-01 | `4aab386` |
| CP-78 | RF-46 | Broker activo con timeout de lectura de 300 ms y proveedor registrado | **Normal:** enviar 2 solicitudes sucesivas intercaladas con líneas vacías por la misma conexión TCP. **Límite:** dejar la conexión inactiva tras recibir las 2 respuestas | Las líneas vacías se ignoran, las 2 respuestas llegan en orden (`s-1`, `s-2`) y la conexión se cierra automáticamente tras vencer el timeout de lectura | Ignoró las líneas vacías, devolvió `s-1` y `s-2` en orden y cerró el socket (`readLine() == null`) al vencer el timeout | Aprobado | 2026-12-01 | `4aab386` |
| CP-79 | RF-46, RF-47 | Broker activo con conexión TCP abierta | **Error (E003):** enviar una línea que no es JSON válido (`{json-invalido`) y luego una solicitud válida por la misma conexión | Primera línea responde `PARAMETROS_INVALIDOS` («JSON malformado») sin reenviar a ningún proveedor; la segunda se atiende con normalidad | Devolvió `PARAMETROS_INVALIDOS` («JSON malformado») y la conexión siguió atendiendo la solicitud posterior | Aprobado | 2026-12-01 | `4aab386` |
| CP-80 | RF-47 | Broker activo y proveedor `gestorTiendas` registrado | **Error (E003):** enviar JSON válido sin `idSolicitud`, sin `nombreServicio` o sin `nombreOperacion` (tanto hacia `gestorTiendas` como hacia `broker`) | Todas responden `PARAMETROS_INVALIDOS` (E003) sin reenviar la solicitud al proveedor | 1.ª ejecución (`dc29616`): fallida (ver sección 6.1). 2.ª ejecución (`169bce4`) y final (`4aab386`): las 5 variantes devolvieron `PARAMETROS_INVALIDOS` con 0 llamadas al proveedor | Aprobado | 2026-12-01 | `4aab386` |
| CP-81 | RF-48 | Broker activo sin proveedor para `servicioInexistente` | **Error (E001):** enviar solicitud a `servicioInexistente` | Respuesta `SERVICIO_DESCONOCIDO` («Servicio desconocido: servicioInexistente») sin intentar conexión | Devolvió `SERVICIO_DESCONOCIDO` con el mensaje esperado y 0 intentos de conexión | Aprobado | 2026-12-01 | `4aab386` |
| CP-82 | RF-49 | Broker activo y proveedor registrado para `inventario` | **Error (E002):** enviar `broker.operacionInexistente`. **Límite:** enviar `inventario.operacionInexistente` | Al servicio `broker`: `OPERACION_NO_SOPORTADA` («Operacion no encontrada en el broker»). A `inventario`: se reenvía al proveedor y se devuelve su respuesta | `broker` respondió `OPERACION_NO_SOPORTADA` («Operacion no encontrada en el broker»); `inventario` fue reenviado y devolvió la respuesta del proveedor | Aprobado | 2026-12-01 | `4aab386` |
| CP-83 | RF-53 | Broker activo con proveedor que cierra sin responder o lanza fallo inesperado | **Error (E999):** enviar solicitud que provoca cierre abrupto, conexión rechazada o excepción inesperada; luego enviar otra solicitud válida | Responde `ERROR_INTERNO` (E999) con mensaje descriptivo sin detener el Broker ni afectar conexiones posteriores | Devolvió `ERROR_INTERNO` con causa descriptiva y el Broker siguió atendiendo nuevas solicitudes | Aprobado | 2026-12-01 | `4aab386` |
| CP-84 | RF-50 | Broker con timeouts configurados y proveedor que acepta conexión sin responder | **Normal:** proveedor responde dentro del límite. **Error (E005):** proveedor excede el timeout de lectura | Normal: `EXITO`. Error: `TIMEOUT` (E005) con mensaje «Tiempo de espera agotado al contactar al proveedor» | Dentro del límite respondió `EXITO`; proveedor lento devolvió `TIMEOUT` con el mensaje exacto | Aprobado | 2026-12-01 | `4aab386` |
| CP-85 | RF-51 | Broker con 2 reintentos (3 intentos totales) y espera entre intentos; otro caso con 0 reintentos | **Normal:** proveedor falla 1 o 2 veces y responde en el 2.º o 3.º intento. **Límite:** con 0 reintentos falla en el 1.º | Devuelve la respuesta del primer intento exitoso respetando la espera configurada; con 0 reintentos realiza exactamente 1 intento | Devolvió `EXITO` en el 2.º y 3.º intento tras esperar el tiempo configurado; con 0 reintentos hizo exactamente 1 intento | Aprobado | 2026-12-01 | `4aab386` |
| CP-86 | RF-51 | Broker con 2 reintentos (3 intentos totales) | **Error (E005/E999):** todos los intentos fallan por timeout o por error de comunicación | Se ejecutan 3 intentos y se devuelve el error del último intento (`TIMEOUT` o `ERROR_INTERNO`) conservando `idSolicitud` | Ejecutó los 3 intentos y devolvió `TIMEOUT` o `ERROR_INTERNO` según el fallo del último intento | Aprobado | 2026-12-01 | `4aab386` |
| CP-87 | RF-52 | Proveedor inalcanzable registrado con umbral de fallos configurado | **Normal (E004):** enviar solicitudes fallidas consecutivas hasta alcanzar el umbral y enviar una solicitud adicional | Al alcanzar el umbral, la siguiente solicitud recibe `PROVEEDOR_NO_REGISTRADO` («Proveedor no disponible: \<servicio\>») sin contactar al proveedor | Al alcanzar el umbral respondió `PROVEEDOR_NO_REGISTRADO` («Proveedor no disponible: inventario») con 0 intentos de conexión adicionales | Aprobado | 2026-12-01 | `4aab386` |
| CP-88 | RF-52 | Proveedor con fallos acumulados o marcado como no disponible | **Límite:** (a) un éxito antes del umbral; (b) vencimiento del enfriamiento; (c) nuevo registro o actualización; (d) enfriamiento de 0 ms | (a) Reinicia contador a 0; (b) reactiva y reinicia conteo; (c) reactiva de inmediato; (d) nunca bloquea solicitudes | Los cuatro escenarios límite reactivaron o reiniciaron el contador conforme a las reglas de RF-52 | Aprobado | 2026-12-01 | `4aab386` |
| CP-89 | RF-54 | Broker iniciado con pool de 16 hilos y proveedor activo | **Normal y límite:** lanzar 20 clientes simultáneos enviando `gestorTiendas.listarTiendas` al mismo tiempo | Las conexiones que exceden los 16 hilos esperan en cola y los 20 clientes reciben `EXITO` con su propio `idSolicitud` sin rechazos | Los 20 clientes simultáneos recibieron `EXITO` con su `idSolicitud` correspondiente y 0 rechazos | Aprobado | 2026-12-01 | `4aab386` |
| CP-90 | RF-55 | Broker con bitácora inyectada | **Normal:** solicitud exitosa, error sin proveedor y JSON inválido. **Límite:** mensaje de error > 120 caracteres y con saltos de línea | Formato `[BROKER] <fecha> [<hilo>] id=<id> <servicio>.<op> -> <destino> \| <resultado> \| <n> ms`; JSON inválido como `(JSON no interpretable)`; recorte a 120 chars en una sola línea | Todas las líneas cumplieron el formato exacto, el JSON inválido apareció como `(JSON no interpretable)` y los mensajes largos se recortaron a 120 caracteres en una línea | Aprobado | 2026-12-01 | `4aab386` |
| CP-91 | RF-56 | Broker con bitácora inyectada | **Normal y límite:** registrar, sustituir y eliminar servicios (existentes e inexistentes), provocar intento fallido y marcar proveedor no disponible | Líneas `[REGISTRO]` con acción y `(sin efecto: el servicio no estaba registrado)` cuando aplica; `[BROKER] ... intento n/total fallo: ...` y `<servicio> marcado como NO DISPONIBLE tras n fallos` | Todas las líneas de registro, intentos fallidos y marca de no disponible coincidieron con el formato especificado | Aprobado | 2026-12-01 | `4aab386` |
| CP-92 | RF-57 | Ninguna | **Normal:** mapa con todas las variables `BROKER_*`. **Límite:** mapa vacío o variables en blanco. **Error:** valor no numérico, negativo o puerto fuera de rango (`-1`, `65536`) | Normal: usa los valores configurados. Límite: usa los valores por defecto (puerto 5000, pool 16, 2000/5000 ms, 2 reintentos, 200 ms, 3 fallos, 30000 ms). Error: lanza `IllegalArgumentException` impidiendo el arranque | Leyó todas las variables, aplicó los valores por defecto cuando faltaban o estaban vacías y rechazó con `IllegalArgumentException` los valores inválidos | Aprobado | 2026-12-01 | `4aab386` |
| CP-93 | RF-58 | Broker activo con una solicitud en curso de 250 ms | **Normal:** invocar `detener()` mientras la solicitud está en proceso e intentar abrir una nueva conexión TCP | La solicitud en curso concluye con `EXITO` (dentro de los 5 s), `isActivo()` pasa a `false` y la nueva conexión TCP es rechazada | La solicitud en curso terminó con `EXITO` («terminada»), el Broker quedó inactivo y rechazó nuevas conexiones | Aprobado | 2026-12-01 | `4aab386` |
| CP-94 | RNF-03 | (a) Broker + proveedor TCP local; (b) pila Docker Compose (`mariadb`, `broker`, `sistema-centralizado`) | Enviar 1,000 solicitudes `gestorTiendas.listarTiendas` a través del Broker y calcular la mediana | Mediana de respuesta `< 10 ms` | Local (`BrokerRendimientoTest`): mediana **`2.53 ms`**. Docker Compose (Sistema 1 real): mediana **`9.41 ms`** (ambas `< 10 ms`) | Aprobado | 2026-12-01 | `4aab386` |
| CP-95 | RNF-04 | (a) Broker + proveedor TCP local; (b) pila Docker Compose (`:6000` directo vs `:5000` Broker) | Enviar 1,000 solicitudes `listarTiendas` directo y vía Broker con **1 cliente** y con **20 clientes simultáneos** | Sobrecosto promedio `< 2 ms` con 1 cliente y sobrecosto en p95 `< 100 ms` con 20 clientes simultáneos | Local: 1 cliente **`+1.16 ms`** prom. (`1.50` vs `2.66 ms`); 20 clientes **`+25.95 ms`** p95 (`14.96` vs `40.91 ms`). Docker Compose: 1 cliente **`-0.02 ms`** prom. (`10.31` vs `10.29 ms`); 20 clientes **`-40.78 ms`** p95 (`171.27` vs `130.49 ms`) | Aprobado | 2026-12-01 | `4aab386` |
| CP-96 | RNF-10 | Código fuente y `pom.xml` del módulo `broker` | Inspeccionar estructura de paquetes, imports de `src/main/java` y ejecutar `mvn -pl broker dependency:tree` | Organizado en `network`, `registry`, `routing`, `util` (y `model`), sin lógica de negocio, sin `java.sql` y sin `mariadb-java-client` | Paquetes verificados (`model`, `network`, `registry`, `routing`, `util`), 0 imports JDBC/negocio; `dependency:tree` solo incluye `gson`, `common` y `junit-jupiter` (test) | Aprobado | 2026-12-01 | `4aab386` |
| CP-97 | RNF-19 | Proveedor de `inventario` detenido y proveedor de `gestorPrecios` activo | Enviar solicitud a `inventario` (falla), luego `broker.registrarProveedor` y luego solicitud a `gestorPrecios` | `inventario` devuelve error sin afectar al Broker; `broker.registrarProveedor` y `gestorPrecios` responden `EXITO` | `inventario` devolvió error; `broker.registrarProveedor` y `gestorPrecios` respondieron `EXITO` («sano-ok») | Aprobado | 2026-12-01 | `4aab386` |
| CP-98 | RNF-20 | Broker activo en puerto TCP | Enviar 100 líneas que no son JSON seguidas y después una solicitud `broker.registrarProveedor` válida | Las 100 líneas reciben `PARAMETROS_INVALIDOS`; la solicitud válida responde `EXITO` y el Broker sigue activo | Las 100 líneas devolvieron `PARAMETROS_INVALIDOS`; la solicitud válida devolvió `EXITO` con `isActivo() == true` | Aprobado | 2026-12-01 | `4aab386` |
| CP-99 | RNF-28, RNF-31 | (a) Proveedor simulado que devuelve un `idSolicitud` distinto; (b) Broker con pool de 16 hilos y proveedor activo | (a) Enviar solicitud `id-propio-28`; (b) lanzar 16 solicitudes simultáneas y revisar la bitácora | (a) El cliente recibe error (`ERROR_INTERNO`), nunca la respuesta ajena; (b) la bitácora contiene exactamente 16 líneas `[BROKER]` completas, de una línea y sin mezclarse | (a) Recibió `ERROR_INTERNO` con `resultado == null` y su propio `idSolicitud`; (b) exactamente 16 líneas `[BROKER]` completas sin saltos ni mezclas cumpliendo el patrón de RF-55 | Aprobado | 2026-12-01 | `4aab386` |

## 5. Evidencia por caso

| Caso | Pruebas automatizadas / verificación que lo ejecutan |
|---|---|
| CP-70 | `ManejadorConexionTest` (RF-41), `AdministradorRegistroTest` (registrar y sustituir), `RegistroServiciosTest` (`registrarYBuscar`), `BrokerServerTest` (`registraProveedorYEnruta`) |
| CP-71 | `ManejadorConexionTest` (`registrarConPuertoMinimoOMaximoRespondeExito`), `AdministradorRegistroTest` (`puertoMinimoYMaximoSeAceptanAlRegistrar`) |
| CP-72 | `ManejadorConexionTest` (parámetros ausentes, servicio vacío, puerto fuera de rango y no numérico), `AdministradorRegistroTest` (RF-47), `RegistroServiciosTest` (`validaciones`) |
| CP-73 | `ManejadorConexionTest` (RF-42), `AdministradorRegistroTest` (RF-42), `RegistroServiciosTest` (`sustituirExistente`, `sustituirInexistenteNoRegistra`, `sustituirReactiva`) |
| CP-74 | `ManejadorConexionTest` (RF-43), `AdministradorRegistroTest` (RF-43), `RegistroServiciosTest` (`eliminar`) |
| CP-75 | `BrokerCajaNegraTest` (`registroEnMemoriaSePierdeAlReiniciar`), `RegistroServiciosTest` (`getServiciosEsCopia`) |
| CP-76 | `BrokerServerTest` (`registraProveedorYEnruta`), `EnrutadorTest` (`enrutaAlProveedorYDevuelveRespuesta`), `ConectorProveedorTest` (`devuelveLaRespuestaDelProveedorCuandoCorrespondeALaSolicitud`) |
| CP-77 | `EnrutadorTest` (`unaRespuestaDeErrorNoSeReintenta`) |
| CP-78 | `BrokerCajaNegraTest` (`multiplesSolicitudesEnMismaConexionYCierrePorInactividad`), `ManejadorConexionTest` (`jsonMalformadoRespondeParametrosInvalidosYLaConexionSigueAtendiendo`) |
| CP-79 | `BrokerServerTest` (`iniciaYRespondeJsonMalformado`), `ManejadorConexionTest` (`jsonMalformadoRespondeParametrosInvalidosYLaConexionSigueAtendiendo`), `JsonBrokerTest` (`deserializarJsonVacioLanza`) |
| CP-80 | `BrokerCajaNegraTest` (`solicitudSinCamposObligatoriosRespondeParametrosInvalidos`), `EnrutadorTest` (`solicitudInvalidaLanza`) |
| CP-81 | `BrokerServerTest` (`servicioDesconocidoNoTumbaServidor`), `EnrutadorTest` (`servicioDesconocido`, `servicioSinProveedorRespondeServicioDesconocidoSinContactarANadie`) |
| CP-82 | `ManejadorConexionTest` (`operacionDesconocidaDelBrokerRespondeNoSoportadaConservandoElId`), `AdministradorRegistroTest` (`operacionDesconocidaRespondeOperacionNoSoportadaSinCambiarElRegistro`), `BrokerCajaNegraTest` (`operacionDesconocidaDeNegocioSeReenviaAlProveedor`) |
| CP-83 | `EnrutadorTest` (`proveedorSinRespuesta`, `excepcionNoPrevistaDelEnvioRespondeErrorInternoSinPropagarse`), `ConectorProveedorTest` (`proveedorQueCierraSinResponderSeTrataComoFallo`, `conexionRechazadaSeTrataComoFalloDeComunicacion`) |
| CP-84 | `ConectorProveedorTest` (`proveedorQueNoRespondeAgotaElTiempoLimiteDeLectura`, `tiemposLimiteDebenSerPositivosYUnMilisegundoEsElMinimoAceptado`), `EnrutadorTest` (`usaElTimeoutDeLecturaConfigurado`) |
| CP-85 | `PoliticaReintentosTest` (RF-51: éxito en 1.º, 2.º y último intento; espera configurada; 0 reintentos), `EnrutadorTest` (`falloDeComunicacionSeguidoDeExitoDevuelveLaRespuestaYAnotaElIntento`) |
| CP-86 | `PoliticaReintentosTest` (`siTodosLosIntentosFallanSePropagaElErrorDelUltimoEInformaCadaUno`), `EnrutadorTest` (`reintentaHastaAgotarLosIntentos`, `siTodosLosIntentosAgotanElTiempoRespondeTimeoutConElIdYSumaUnFallo`, `siTodosLosIntentosFallanPorComunicacionRespondeErrorInternoConLaCausa`) |
| CP-87 | `BrokerServerTest` (`usaLaConfiguracionDeResilienciaRecibida`), `EnrutadorTest` (`proveedorNoDisponibleNoSeContacta`, `fallosRepetidosMarcanElProveedorNoDisponible`, `alAlcanzarElUmbralElProveedorQuedaNoDisponibleYYaNoSeContacta`) |
| CP-88 | `RegistroServiciosTest` (`exitoLimpiaLosFallos`, `elEnfriamientoVenceYReactiva`, `registrarDeNuevoReactiva`, `sustituirReactiva`, `conEnfriamientoDeCeroMilisegundosElProveedorNuncaQuedaFuera`, `conUmbralDeUnFalloBastaUnFalloParaMarcarAlProveedor`) |
| CP-89 | `BrokerCajaNegraTest` (`veinteClientesSimultaneosConPoolDeDieciseis`), `RegistroServiciosTest` (pruebas de concurrencia de RF-54) |
| CP-90 | `BitacoraBrokerTest` (RF-55: solicitud exitosa, error sin proveedor, JSON no interpretable, recorte a 120 chars en 1 línea), `BrokerServerTest` (`laBitacoraAnotaRegistroSolicitudesYErrores`) |
| CP-91 | `BitacoraBrokerTest` (RF-56: intento fallido y cambios de registro), `EnrutadorTest` (`laBitacoraAnotaLosIntentosFallidosYLaMarcaDeNoDisponible`), `AdministradorRegistroTest` (RF-56) |
| CP-92 | `ConfiguracionBrokerTest` (RF-57: valores por defecto, lectura de variables, vacías, no numéricas, fuera de rango y mapa nulo) |
| CP-93 | `BrokerCajaNegraTest` (`apagadoOrdenadoConcluyeSolicitudEnCurso`), `PoliticaReintentosTest` (`siElHiloSeInterrumpeDuranteLaEsperaSeDejanDeReintentar`) |
| CP-94 | `BrokerRendimientoTest` (`latenciaYSobrecostoDelBroker`) + medición complementaria con Docker Compose contra Sistema 1 real |
| CP-95 | `BrokerRendimientoTest` (`latenciaYSobrecostoDelBroker`) + medición complementaria con Docker Compose contra Sistema 1 real |
| CP-96 | `BrokerArquitecturaTest` (`organizacionDePaquetesYSinLogicaDeNegocio`, `pomSinDependenciaDeBaseDeDatos`) + `mvn -pl broker dependency:tree` |
| CP-97 | `BrokerCajaNegraTest` (`caidaDeUnProveedorNoAfectaOtrosServiciosNiRegistro`) |
| CP-98 | `BrokerCajaNegraTest` (`cienSolicitudesMalFormadasSeguidasDeUnaValida`) |
| CP-99 | `BrokerCajaNegraTest` (`respuestaConIdSolicitudDistintoSeRechaza`, `bitacoraConDieciseisSolicitudesSimultaneasNoMezclaLineas`), `ConectorProveedorTest` (`respuestaConOtroIdSeRechaza`) |

## 6. Defectos y observaciones

### 6.1 CP-80: solicitudes JSON válidas sin `idSolicitud`, `nombreServicio` o `nombreOperacion` (RF-47)

| Ejecución | Versión | Resultado |
|---|---|---|
| 1.ª (2026-12-01) | `dc29616` | **Fallido.** Las solicitudes JSON hacia servicios externos sin `idSolicitud`, `nombreServicio` o `nombreOperacion` devolvían `ERROR_INTERNO` en lugar de `PARAMETROS_INVALIDOS`. Además, una solicitud `broker.registrarProveedor` sin `idSolicitud` devolvía `EXITO` y modificaba el registro. |
| 2.ª (2026-12-01) | `169bce4` | **Aprobado.** Las 5 variantes de campos ausentes devuelven `PARAMETROS_INVALIDOS` (E003) y no reenvían ni ejecutan cambios en el registro. |
| Final (2026-12-01) | `4aab386` | **Aprobado.** Sin cambios respecto a la 2.ª ejecución. |

* **Causa:** `ManejadorConexion.atenderSolicitud()` no validaba los campos obligatorios antes de delegar a `AdministradorRegistro` o `Enrutador`. Cuando `Enrutador.enrutar()` lanzaba `IllegalArgumentException`, `ManejadorConexion.procesarSolicitud()` la capturaba en `catch (RuntimeException)` traduciéndola a `ERROR_INTERNO`; y en `AdministradorRegistro` no se verificaba la presencia de `idSolicitud`.
* **Corrección:** commit `169bce4`. Se agregó la validación explícita de `idSolicitud`, `nombreServicio` y `nombreOperacion` en `ManejadorConexion.atenderSolicitud()`, respondiendo `PARAMETROS_INVALIDOS` antes de enrutar o administrar el registro.
* **Impacto:** los clientes del proyecto usan `Solicitud.crear()` (que ya valida estos campos), pero cualquier cliente externo o solicitud mal construida podía recibir `ERROR_INTERNO` en vez de `PARAMETROS_INVALIDOS` o registrar proveedores sin `idSolicitud`.

## 7. Resumen

| Concepto | Valor |
|---|---|
| Casos diseñados | 30 (`CP-70` a `CP-99`) |
| Aprobados en la 1.ª ejecución | 29 |
| Fallidos en la 1.ª ejecución | 1 (`CP-80`, corregido en `169bce4` y aprobado en la 2.ª ejecución) |
| Aprobados en la versión final (`4aab386`) | 30 de 30 (100 %) |
| Pruebas automatizadas del módulo `broker` (`mvn -pl broker test`) | 137 pruebas ejecutadas, 0 fallos, 0 errores |
| Advertencias de Javadoc (`mvn -pl broker javadoc:javadoc`) | 0 advertencias |
