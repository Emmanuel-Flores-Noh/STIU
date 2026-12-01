package mx.uady.inventario.broker.network;

import mx.uady.inventario.broker.registry.RegistroServicios;
import mx.uady.inventario.broker.routing.Enrutador;
import mx.uady.inventario.broker.util.BitacoraBroker;
import mx.uady.inventario.broker.util.ConfiguracionBroker;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Servidor TCP del broker con atencion concurrente mediante pool de hilos.
 */
public class BrokerServer {

    private final int puerto;
    private final int tamanoPool;
    private final int timeoutMillis;
    private final ConfiguracionBroker configuracion;
    private final RegistroServicios registro;
    private final Enrutador enrutador;
    private final BitacoraBroker bitacora;
    private final ExecutorService pool;

    // Volatile para que sea visible a otros threads
    private volatile boolean activo;
    private ServerSocket serverSocket;
    private Thread hiloAceptor;


    /**
     * Constructor para crear un broker
     * @param puerto El puerto en el que se abrira el servicio
     * @param tamanoPool La cantidad de peticiones que va admitir a la vez
     */
    public BrokerServer(int puerto, int tamanoPool) {
        this(puerto, tamanoPool, 5000);
    }

    /**
     * Constructor para crear un broker
     * @param puerto El puerto en el que se abrira el servicio
     * @param tamanoPool La cantidad de peticiones que va admitir a la vez (cantidad de threads)
     * @param timeoutMillis EL tiempo en milisegundos que sobrepasados hara timeout
     */
    public BrokerServer(int puerto, int tamanoPool, int timeoutMillis) {
        this(configuracionCompatible(puerto, tamanoPool, timeoutMillis));
    }

    /**
     * Constructor con la configuracion de resiliencia del broker.
     * El timeout de lectura se usa tambien como timeout del socket del cliente.
     * La bitacora de solicitudes se escribe en la consola.
     * @param configuracion puerto, pool, timeouts, reintentos y umbral de no disponible
     */
    public BrokerServer(ConfiguracionBroker configuracion) {
        this(configuracion, BitacoraBroker.consola());
    }

    /**
     * Constructor con la configuracion de resiliencia y la bitacora de solicitudes.
     * @param configuracion puerto, pool, timeouts, reintentos y umbral de no disponible
     * @param bitacora bitacora donde se anotan las solicitudes y los cambios del registro
     * @throws NullPointerException si la configuracion o la bitacora son nulas
     */
    public BrokerServer(ConfiguracionBroker configuracion, BitacoraBroker bitacora) {
        this.configuracion = java.util.Objects.requireNonNull(configuracion, "La configuracion es obligatoria");
        this.bitacora = java.util.Objects.requireNonNull(bitacora, "La bitacora es obligatoria");
        this.puerto = configuracion.puerto();
        this.tamanoPool = configuracion.tamanoPool();
        this.timeoutMillis = configuracion.timeoutLecturaMillis();
        this.registro = new RegistroServicios(configuracion);
        this.enrutador = new Enrutador(configuracion, bitacora);
        this.pool = Executors.newFixedThreadPool(tamanoPool);
    }

    /**
     * Traduce los constructores anteriores (un solo timeout) a la configuracion
     * nueva. Se conservan sin reintentos para no cambiar el comportamiento previo.
     */
    private static ConfiguracionBroker configuracionCompatible(int puerto, int tamanoPool, int timeoutMillis) {
        ConfiguracionBroker base = ConfiguracionBroker.porDefecto();
        return new ConfiguracionBroker(
                puerto,
                tamanoPool,
                timeoutMillis,
                timeoutMillis,
                0,
                0,
                base.fallosParaIndisponible(),
                base.tiempoIndisponibleMillis());
    }

    /**
     * Inicia el broker
     * Inicializa el server socket y crea un hilo para aceptar las peticiones
     */
    public void iniciar() {
        if ( activo ) {
            return;
        }

        try {
            serverSocket = new ServerSocket(puerto);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo abrir el ServerSocket en el puerto " + puerto, e);
        }

        activo = true;

        hiloAceptor = new Thread(this::aceptarConexiones, "broker-acceptor");
        hiloAceptor.setDaemon(false);
        hiloAceptor.start();
    }

    /**
     * Bucle aceptor de conexiones TCP entrantes.
     *
     * <p>Cada conexion aceptada se envia al pool fijo de hilos ({@link #pool}). Si todos
     * los hilos estan ocupados, la tarea queda en la cola interna del ejecutor en espera
     * de un hilo libre sin rechazar la conexion (RF-54).</p>
     */
    private void aceptarConexiones() {
        while (activo) {
            try {
                Socket cliente = serverSocket.accept();
                // Cada conexion se encola en el pool fijo para atenderse en paralelo.
                pool.submit(new ManejadorConexion(cliente, registro, enrutador, timeoutMillis, bitacora));
            } catch (IOException e) {
                // Al llamar a detener() se cierra el ServerSocket y accept() lanza IOException;
                // si activo ya es false, es la salida esperada del bucle.
                if (!activo) {
                    break;
                }
            }
        }
    }

    /**
     * Detiene el broker de forma ordenada: cierra el {@link ServerSocket} para dejar de
     * aceptar nuevas conexiones y concede hasta 5 segundos a las solicitudes en curso antes
     * de interrumpir los hilos restantes (RF-58).
     */
    public void detener() {
        activo = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignored) {
        }
        pool.shutdown();

        // Concede hasta 5 s para concluir solicitudes en curso; si vencen, fuerza la interrupcion.
        try {
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Devuelve el registro en memoria de proveedores del broker.
     *
     * @return el registro de servicios
     */
    public RegistroServicios getRegistro() {
        return registro;
    }

    /**
     * Devuelve el enrutador encargado de reenviar solicitudes a los proveedores.
     *
     * @return el enrutador del broker
     */
    public Enrutador getEnrutador() {
        return enrutador;
    }

    /**
     * Devuelve la configuracion de red y resiliencia con la que se creo el broker.
     *
     * @return la configuracion del broker
     */
    public ConfiguracionBroker getConfiguracion() {
        return configuracion;
    }

    /**
     * Bitacora donde el broker anota las solicitudes atendidas y los cambios del registro.
     *
     * @return la bitacora del broker
     */
    public BitacoraBroker getBitacora() {
        return bitacora;
    }

    /**
     * Devuelve el puerto TCP en el que escucha el broker.
     * Si el servidor ya inicio con puerto efimero ({@code 0}), retorna el puerto asignado por el sistema operativo.
     *
     * @return puerto de escucha activo o configurado
     */
    public int getPuerto() {
        if (serverSocket != null && serverSocket.isBound() && !serverSocket.isClosed()) {
            return serverSocket.getLocalPort();
        }
        return puerto;
    }

    /**
     * Indica si el servidor esta aceptando conexiones TCP.
     *
     * @return {@code true} si el broker se encuentra iniciado y activo
     */
    public boolean isActivo() {
        return activo;
    }

    /**
     * Alias de {@link #getRegistro()} mantenido por compatibilidad.
     *
     * @return el registro de servicios del broker
     */
    public RegistroServicios getRegistry() {
        return getRegistro();
    }

    /**
     * Alias de {@link #getEnrutador()} mantenido por compatibilidad.
     *
     * @return el enrutador del broker
     */
    public Enrutador getRouter() {
        return getEnrutador();
    }
}
