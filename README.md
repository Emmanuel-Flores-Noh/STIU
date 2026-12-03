# Sistema de Trazabilidad e Inventarios UADY (STIU)

Integración de dos sistemas de inventario de los almacenes de la UADY mediante el **patrón Broker**.

- **Sistema 1 (centralizado / proveedor):** registra productos y unidades, genera un QR por unidad, registra ventas y guarda todo en MariaDB.
- **Sistema 2 (cliente):** aplicación de escritorio con la que un proveedor consulta inventario, precios y QR, y registra ventas a tiendas.
- **Broker:** registra los servicios disponibles y envía cada solicitud al proveedor que la atiende.

```mermaid
flowchart LR
    C[Sistema 2<br/>cliente] -- TCP / JSON --> B[Broker<br/>:5000]
    B -- TCP / JSON --> S[Sistema 1<br/>:6000]
    S -. registrarProveedor .-> B
    S -- JDBC --> D[(MariaDB<br/>:3306)]
```

[Documentación formato javadoc](https://emmanuel-flores-noh.github.io/STIU/)

## Requerimientos

- Docker y Docker Compose
- Puertos libres:
    - 3306 (MariaDB)
    - 5000 (Broker)
    - 6000 (Sistema 1)
- Java 21 (JDK 21) y Maven 3.9 o superior, para compilar y probar
- Entorno gráfico para las interfaces Swing

## Instalación

```bash
git clone https://github.com/Emmanuel-Flores-Noh/STIU.git
cd STIU
cp .env.example .env
```

En `.env` define `DB_ROOT_PASSWORD` y `DB_PASSWORD`, que son obligatorias. La primera vez que arranca, MariaDB ejecuta los scripts de [docker/mariadb/init/](docker/mariadb/init/), que crean las tablas y cargan datos de ejemplo. Para reiniciar la base desde cero usa `docker compose down -v`.

## Compilación

```bash
mvn clean package
```

Cada módulo genera su jar con todas sus dependencias en `target/`: `broker.jar`, `sistema-centralizado.jar` y `sistema-cliente.jar`.

## Ejecución

Levanta MariaDB, el Broker y el Sistema 1:

```bash
docker compose up --build
```

Ejecuta el Sistema 2 en tu equipo (se conecta a `localhost:5000`):

```bash
java -jar sistema-cliente/target/sistema-cliente.jar
```

También puede correr en Docker con `docker compose --profile client up --build` si tienes un servidor X11.

### Interfaz gráfica del Sistema 1

En Docker el Sistema 1 corre sin pantalla: atiende al Broker, pero no abre su ventana (en la bitácora aparece `[UI] Entorno sin pantalla: interfaz gráfica deshabilitada.`). Para usar la interfaz del administrador, ejecuta el Broker y el Sistema 1 con sus jar y deja solo MariaDB en Docker:

1. Compila los jar (`mvn clean package`) y detén la pila si está encendida (`docker compose down`).
2. Levanta solo la base: `docker compose up -d mariadb`.
3. En una terminal, inicia el Broker:

    ```bash
    java -jar broker/target/broker.jar
    ```

4. En otra terminal, carga `.env`, apunta los hosts a tu equipo e inicia el Sistema 1. Se abre la ventana **Inventario UADY - Administrador** y el sistema se registra en el Broker.

    Linux o macOS:

    ```bash
    set -a; . ./.env; set +a
    export DB_HOST=localhost BROKER_HOST=localhost SERVICE_HOST=localhost QR_DIR=storage/qr
    java -jar sistema-centralizado/target/sistema-centralizado.jar
    ```

    Windows (PowerShell):

    ```powershell
    Get-Content .env | Where-Object { $_ -match '^\s*[A-Z_]+=' } | ForEach-Object {
        $nombre, $valor = $_ -split '=', 2; Set-Item "env:$nombre" $valor
    }
    $env:DB_HOST = "localhost"; $env:BROKER_HOST = "localhost"
    $env:SERVICE_HOST = "localhost"; $env:QR_DIR = "storage/qr"
    java -jar sistema-centralizado/target/sistema-centralizado.jar
    ```

5. Si también quieres el Sistema 2, ejecútalo como siempre: `java -jar sistema-cliente/target/sistema-cliente.jar`.

El Broker también corre como jar porque, dentro de Docker, no puede alcanzar al Sistema 1 en `localhost`. Los QR generados se guardan en `storage/qr/`, que está en `.gitignore`.

**Desde el IDE:** usa las configuraciones de [.run/](.run/) con JDK 21. Levanta solo la base con `docker compose up -d mariadb` y, como los servicios corren fuera de Docker, cambia en `.env` `DB_HOST`, `BROKER_HOST` y `SERVICE_HOST` a `localhost`, y define `QR_DIR=storage/qr`. El Sistema 1 lee `.env` desde su configuración de ejecución; si lo lanzas con `java -jar`, exporta antes `DB_HOST`, `DB_USER` y `DB_PASSWORD`.

**Orden de arranque:** `docker compose up` inicia MariaDB, espera a que esté lista, inicia el Broker y por último el Sistema 1, que se registra en el Broker al arrancar. El Sistema 2 se abre cuando la pila ya está arriba; si el Sistema 1 aún no se registra, muestra un aviso con la opción de reintentar.

Todas las variables (puertos, timeouts, reintentos, zona horaria) están explicadas en [.env.example](.env.example).

## Pruebas

```bash
mvn test
```

Ejecuta las pruebas unitarias, que no necesitan base de datos. Las pruebas contra MariaDB están marcadas con `@Tag("mariadb")` y se ejecutan con el perfil `integracion`:

```bash
docker compose up -d mariadb
DB_HOST=localhost DB_PASSWORD=<tu contraseña> mvn -Pintegracion test
```

Las pruebas que levantan la pila completa con Docker (MariaDB, Broker y Sistema 1 reales) están marcadas con `@Tag("docker")` y se ejecutan con el perfil `docker`. No usan tu `.env` ni los puertos del host, así que pueden correr con tu pila local encendida:

```bash
mvn install -DskipTests
mvn -Pdocker test
```

La primera ejecución construye las imágenes y tarda unos minutos.

El nombre de cada prueba empieza con el requisito del ERS que cubre, por ejemplo `RF-07`. Los planes de pruebas de caja negra de la entrega final, con el caso `CP-xx` que ejecuta cada prueba, están en [docs/04_entrega_final/](docs/04_entrega_final/).

## Documentación Javadoc

El Javadoc HTML de los cuatro módulos se genera con un solo comando (common debe estar instalado antes):

```bash
mvn install -DskipTests
mvn site site:stage -DskipTests
```

Abre `target/staging/index.html`. El Javadoc conjunto de los cuatro módulos queda en `target/staging/apidocs/` y el de cada módulo en `target/staging/<módulo>/apidocs/`. Para revisar las advertencias de un solo módulo: `mvn -pl broker javadoc:javadoc`.

El mismo sitio se publica en [GitHub Pages](https://emmanuel-flores-noh.github.io/STIU/) en cada push a `main`.

## Estructura

```text
common/                 Contrato compartido: mensajes, códigos de error, modelos y Gson
broker/                 Registro de servicios, enrutamiento y reintentos
sistema-centralizado/   Sistema 1: servidor TCP, lógica de negocio, QR, JDBC e interfaz
sistema-cliente/        Sistema 2: cliente TCP e interfaz
docker/mariadb/init/    Esquema y datos iniciales de la base de datos
docker/mariadb/pruebas/ Datos de carga (1,000 unidades) que se cargan a mano para las pruebas del Sistema 2
docs/                   Documentación por etapa
.github/workflows/      CI: validación de commits y publicación del Javadoc
```

Dentro de cada módulo el código se separa en los paquetes `network`, `service`, `repository`, `controller`, `view`, `model` y `util`.

## Decisiones técnicas

- **Patrón Broker:** el cliente solo conoce al Broker y le pide un servicio y una operación. El Sistema 1 se registra al arrancar, así que puede cambiar de ubicación sin tocar el cliente.
- **Sockets TCP con JSON:** cada mensaje es un JSON en una sola línea. Gson se configura en un solo lugar para que los tres componentes lo usen igual.
- **Módulo common:** el formato de los mensajes y los nombres de servicios y operaciones se comparten como constantes, no como texto suelto.
- **Concurrencia:** el Broker y el Sistema 1 atienden varias conexiones con pools de hilos. Las interfaces hacen las llamadas de red y de base de datos en segundo plano para no congelarse.
- **Tolerancia a fallos:** el Broker tiene timeouts de conexión y de lectura, reintenta un número limitado de veces y deja de usar por un tiempo a un proveedor que falla varias veces seguidas.
- **Capas en el Sistema 1:** red, servicios y repositorios. Los servicios tienen una versión con JDBC y otra en memoria para las pruebas.
- **JDBC sin ORM:** control directo del SQL. Las escrituras usan transacciones que se deshacen si algo falla.
- **MVC con Swing y FlatLaf:** los controladores se prueban con vistas y servicios falsos.
- **Configuración por variables de entorno:** se valida al arrancar y las contraseñas solo están en `.env`.
- **Docker en dos etapas:** se compila con Maven y solo se copia el jar a una imagen ligera de Java. Los healthchecks controlan el orden de arranque.

## Documentación

- [Documentación inicial](docs/01_documentacion_inicial/): requisitos, casos de uso, base de datos y contrato de interacciones.
- [Entrega de arquitectura](docs/02_entrega_arquitectura/): diagramas de componentes, de secuencia y de despliegue.
- [Entrega de construcción](docs/03_entrega_construccion/): propuesta, ERS y diagramas de clases.
- [Entrega final](docs/04_entrega_final/): planes de pruebas de caja negra (CP-01 a CP-127) y manuales.
