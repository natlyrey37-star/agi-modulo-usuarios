package co.edu.sena.agi.dto;

import co.edu.sena.agi.modelo.Progreso;
import java.time.LocalDate;

/**
 * Avance de una persona en una guía, tal como lo entrega el servicio web de progreso.
 *
 * @param idProgreso id del registro de avance
 * @param idGuia     id de la guía
 * @param tituloGuia título de la guía
 * @param categoria  nombre de la categoría de la guía
 * @param estado     "pendiente", "en curso" o "completada"
 * @param fecha      fecha del último cambio (AAAA-MM-DD)
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
public record ProgresoDto(Integer idProgreso, Integer idGuia, String tituloGuia, String categoria,
                          String estado, LocalDate fecha) {

    /**
     * Convierte la entidad en el objeto que se envía como JSON.
     *
     * @param progreso entidad leída de la base de datos (con su guía y su categoría)
     * @return avance para la API
     */
    public static ProgresoDto desdeEntidad(Progreso progreso) {
        return new ProgresoDto(progreso.getIdProgreso(), progreso.getGuia().getIdGuia(),
                progreso.getGuia().getTitulo(), progreso.getGuia().getCategoria().getNombreCategoria(),
                progreso.getEstado(), progreso.getFecha());
    }
}
