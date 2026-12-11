package co.edu.sena.agi.excepcion;

/**
 * Se lanza cuando un servicio web protegido se llama sin haber iniciado sesión.
 * La API la convierte en una respuesta 401.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
public class NoAutenticadoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @param mensaje texto que se le muestra a la persona
     */
    public NoAutenticadoException(String mensaje) {
        super(mensaje);
    }
}
