package mx.uady.inventario.common.json;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Fabrica centralizada de instancias Gson para todo el proyecto.
 */
public final class GsonFactory {

    /**
     * Contructor para el Gson usado para el proyecto
     */
    private GsonFactory() {}

    /**
     * Crea un constructor para gson que se utilizará en el proyecto
     * @return Retorna un builder gson
     */
    private static Gson create() {
        return new GsonBuilder()
                .registerTypeAdapter(java.time.LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }

    /**     Gson por defecto    */
    public static final Gson DEFAULT = create();
}
