package co.edu.sena.agi.excepcion;

/**
 * Se lanza cuando la persona inició sesión pero su rol no le permite usar el servicio
 * (por ejemplo, una cuenta "usuario" que intenta eliminar una guía). La API responde 403.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
public class AccesoDenegadoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @param mensaje texto que se le muestra a la persona
     */
    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
