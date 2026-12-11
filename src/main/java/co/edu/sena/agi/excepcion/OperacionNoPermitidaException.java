package co.edu.sena.agi.excepcion;

/**
 * Se lanza cuando una petición es válida pero rompe una regla del negocio: eliminar una
 * categoría que todavía tiene guías, eliminar la propia cuenta o dejar a AGI sin administradores.
 * La API responde 409.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
public class OperacionNoPermitidaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @param mensaje texto que se le muestra a la persona
     */
    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
