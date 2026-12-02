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

