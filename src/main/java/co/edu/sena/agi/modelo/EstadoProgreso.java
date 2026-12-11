package co.edu.sena.agi.modelo;

import java.util.List;

/**
 * Estados del avance de una persona en una guía. Son los mismos valores que admite la
 * columna {@code progreso.estado} (restricción CHECK chk_progreso_estado).
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
public final class EstadoProgreso {

    /** La guía quedó asignada pero la persona todavía no la abre. */
    public static final String PENDIENTE = "pendiente";

    /** La persona abrió la guía y va en algún paso. */
    public static final String EN_CURSO = "en curso";

    /** La persona llegó al último paso y terminó la guía. */
    public static final String COMPLETADA = "completada";

    /** Valores permitidos, en el orden natural del avance. */
    public static final List<String> VALORES = List.of(PENDIENTE, EN_CURSO, COMPLETADA);

    /** Clase de constantes: no se crean objetos de ella. */
    private EstadoProgreso() {
    }
}
