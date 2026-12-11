package co.edu.sena.agi.repositorio;

import co.edu.sena.agi.modelo.Progreso;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio de Spring Data JPA para la tabla {@code progreso}.
 * <p>
 * {@code @EntityGraph} trae la guía y su categoría en la misma consulta, porque la respuesta
 * del servicio web muestra el título de la guía y el nombre de la categoría.
 * </p>
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
public interface ProgresoRepository extends JpaRepository<Progreso, Integer> {

    /** Avance de una persona en todas sus guías, de la más reciente a la más antigua. */
    @EntityGraph(attributePaths = {"guia", "guia.categoria"})
    List<Progreso> findByUsuarioIdUsuarioOrderByFechaDescIdProgresoDesc(Integer idUsuario);

    /** Avance de una persona en una guía (como máximo hay uno). */
    @EntityGraph(attributePaths = {"guia", "guia.categoria"})
    Optional<Progreso> findByUsuarioIdUsuarioAndGuiaIdGuia(Integer idUsuario, Integer idGuia);

    /** Cuántas guías tiene una persona en un estado (para el resumen). */
    long countByUsuarioIdUsuarioAndEstado(Integer idUsuario, String estado);
}
