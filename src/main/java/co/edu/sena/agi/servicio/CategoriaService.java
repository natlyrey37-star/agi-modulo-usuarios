package co.edu.sena.agi.servicio;

import co.edu.sena.agi.dto.CategoriaDto;
import co.edu.sena.agi.dto.CategoriaFormulario;
import co.edu.sena.agi.excepcion.DatoDuplicadoException;
import co.edu.sena.agi.excepcion.OperacionNoPermitidaException;
import co.edu.sena.agi.excepcion.RecursoNoEncontradoException;
import co.edu.sena.agi.modelo.Categoria;
import co.edu.sena.agi.repositorio.CategoriaRepository;
import co.edu.sena.agi.repositorio.GuiaRepository;
import java.util.Locale;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio de las categorías de guías.
 * <p>
 * Hasta la versión 5.0 solo se consultaban; desde la versión 6.0 el servicio web de
 * categorías también las crea, las renombra y las elimina, con dos reglas:
 * no se repite el nombre y no se elimina una categoría que todavía tiene guías.
 * </p>
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@Service
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final GuiaRepository guiaRepository;

    /**
     * @param categoriaRepository acceso a la tabla categoria
     * @param guiaRepository      consulta de las guías de cada categoría
     */
    public CategoriaService(CategoriaRepository categoriaRepository, GuiaRepository guiaRepository) {
        this.categoriaRepository = categoriaRepository;
        this.guiaRepository = guiaRepository;
    }

    /**
     * @return categorías en orden alfabético
     */
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAllByOrderByNombreCategoriaAsc();
    }

    /**
     * @return categorías convertidas al formato de la API
     */
    public List<CategoriaDto> listarCategoriasParaApi() {
        return listarCategorias().stream()
                .map(CategoriaDto::desdeEntidad)
                .toList();
    }

    /**
     * Busca una categoría que debe existir (la que se selecciona en el formulario de guía).
     *
     * @param idCategoria id de la categoría
     * @return categoría encontrada
     */
    public Categoria buscarCategoriaPorId(Integer idCategoria) {
        return categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new RecursoNoEncontradoException("La categoría seleccionada no existe."));
    }

    /**
     * @return cantidad de categorías (para el panel)
     */
    public long contarCategorias() {
        return categoriaRepository.count();
    }

    /**
     * Una categoría en el formato de la API.
     *
     * @param idCategoria id de la categoría
     * @return categoría encontrada
     * @throws RecursoNoEncontradoException si no existe
     */
    public CategoriaDto obtenerCategoriaParaApi(Integer idCategoria) {
        return CategoriaDto.desdeEntidad(buscarCategoriaExistente(idCategoria));
    }

    /**
     * Crea una categoría. El nombre se guarda en minúsculas, igual que las categorías iniciales.
     *
     * @param formulario nombre ya validado
     * @return categoría guardada con su id
     * @throws DatoDuplicadoException si ya existe una categoría con ese nombre
     */
    @Transactional
    public CategoriaDto registrarCategoria(CategoriaFormulario formulario) {
        String nombre = normalizarNombre(formulario.nombreCategoria());
        if (categoriaRepository.existsByNombreCategoriaIgnoreCase(nombre)) {
            throw nombreRepetido();
        }
        Categoria categoria = new Categoria();
        categoria.setNombreCategoria(nombre);
        return CategoriaDto.desdeEntidad(categoriaRepository.save(categoria));
    }

    /**
     * Cambia el nombre de una categoría.
     *
     * @param idCategoria id de la categoría
     * @param formulario  nombre nuevo ya validado
     * @return categoría actualizada
     */
    @Transactional
    public CategoriaDto actualizarCategoria(Integer idCategoria, CategoriaFormulario formulario) {
        Categoria categoria = buscarCategoriaExistente(idCategoria);
        String nombre = normalizarNombre(formulario.nombreCategoria());
        if (categoriaRepository.existsByNombreCategoriaIgnoreCaseAndIdCategoriaNot(nombre, idCategoria)) {
            throw nombreRepetido();
        }
        categoria.setNombreCategoria(nombre);
        return CategoriaDto.desdeEntidad(categoriaRepository.save(categoria));
    }

    /**
     * Elimina una categoría que no tiene guías. La base de datos también lo impide
     * (ON DELETE RESTRICT), pero así la persona recibe un mensaje claro.
     *
     * @param idCategoria id de la categoría
     * @throws OperacionNoPermitidaException si la categoría tiene guías
     */
    @Transactional
    public void eliminarCategoria(Integer idCategoria) {
        Categoria categoria = buscarCategoriaExistente(idCategoria);
        if (guiaRepository.existsByCategoriaIdCategoria(idCategoria)) {
            throw new OperacionNoPermitidaException(
                    "No se puede eliminar la categoría porque tiene guías. Cambie primero la categoría de esas guías.");
        }
        categoriaRepository.delete(categoria);
    }

    /** Busca la categoría de la URL; el mensaje indica el id que no existe. */
    private Categoria buscarCategoriaExistente(Integer idCategoria) {
        return categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una categoría con el id " + idCategoria + "."));
    }

    /** Quita los espacios sobrantes y pasa el nombre a minúsculas. */
    private String normalizarNombre(String nombre) {
        return nombre.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    /** Error 409 que se muestra junto al campo nombreCategoria. */
    private DatoDuplicadoException nombreRepetido() {
        return new DatoDuplicadoException("nombreCategoria", "Ya existe una categoría con ese nombre.");
    }
}
