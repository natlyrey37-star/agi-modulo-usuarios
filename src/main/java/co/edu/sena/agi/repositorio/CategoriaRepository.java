package co.edu.sena.agi.repositorio;

import co.edu.sena.agi.modelo.Categoria;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio de Spring Data JPA para la tabla {@code categoria}.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    /** Lista las categorías en orden alfabético para los menús de selección. */
    List<Categoria> findAllByOrderByNombreCategoriaAsc();

    /** Indica si ya existe una categoría con ese nombre, sin importar mayúsculas (al crear). */
    boolean existsByNombreCategoriaIgnoreCase(String nombreCategoria);

    /** Indica si otra categoría, distinta de la que se edita, ya tiene ese nombre. */
    boolean existsByNombreCategoriaIgnoreCaseAndIdCategoriaNot(String nombreCategoria, Integer idCategoria);
}
