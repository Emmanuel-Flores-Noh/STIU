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

