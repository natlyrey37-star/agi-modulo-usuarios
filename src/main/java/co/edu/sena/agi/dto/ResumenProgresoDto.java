package co.edu.sena.agi.dto;

/**
 * Resumen del avance de una persona en todo el catálogo de guías.
 * Lo usa el panel de la aplicación para mostrar "Ha completado 2 de 3 guías".
 *
 * @param totalGuias        guías disponibles en AGI
 * @param completadas       guías que la persona terminó
 * @param enCurso           guías que la persona empezó y no ha terminado
 * @param sinEmpezar        guías que la persona todavía no abre (o que tiene como pendientes)
 * @param porcentajeAvance  completadas sobre el total, de 0 a 100
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
public record ResumenProgresoDto(long totalGuias, long completadas, long enCurso, long sinEmpezar,
                                 int porcentajeAvance) {

    /**
     * Calcula el resumen a partir de los conteos.
     *
     * @param totalGuias  guías disponibles
     * @param completadas guías terminadas
     * @param enCurso     guías empezadas
     * @return resumen con las guías sin empezar y el porcentaje redondeado
     */
    public static ResumenProgresoDto calcular(long totalGuias, long completadas, long enCurso) {
        long sinEmpezar = Math.max(totalGuias - completadas - enCurso, 0);
        int porcentaje = totalGuias == 0 ? 0 : (int) Math.round(completadas * 100.0 / totalGuias);
        return new ResumenProgresoDto(totalGuias, completadas, enCurso, sinEmpezar, porcentaje);
    }
}
