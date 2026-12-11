package co.edu.sena.agi.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.edu.sena.agi.dto.CategoriaDto;
import co.edu.sena.agi.dto.CategoriaFormulario;
import co.edu.sena.agi.excepcion.DatoDuplicadoException;
import co.edu.sena.agi.excepcion.OperacionNoPermitidaException;
import co.edu.sena.agi.excepcion.RecursoNoEncontradoException;
import co.edu.sena.agi.modelo.Categoria;
import co.edu.sena.agi.repositorio.CategoriaRepository;
import co.edu.sena.agi.repositorio.GuiaRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de las reglas de negocio de las categorías (versión 6.0).
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@DisplayName("Reglas de negocio de categorías")
class CategoriaServiceTest {

    private CategoriaRepository categoriaRepository;
    private GuiaRepository guiaRepository;
    private CategoriaService categoriaService;

    @BeforeEach
    void prepararServicio() {
        categoriaRepository = mock(CategoriaRepository.class);
        guiaRepository = mock(GuiaRepository.class);
        categoriaService = new CategoriaService(categoriaRepository, guiaRepository);
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(invocacion -> {
            Categoria categoria = invocacion.getArgument(0);
            if (categoria.getIdCategoria() == null) {
                categoria.setIdCategoria(4);
            }
            return categoria;
        });
    }

    @Test
    @DisplayName("Crear: el nombre se guarda en minúsculas y sin espacios sobrantes")
    void crearNormalizaElNombre() {
        CategoriaDto categoria = categoriaService.registrarCategoria(new CategoriaFormulario("  Seguridad   Digital "));

        assertEquals(4, categoria.idCategoria());
        assertEquals("seguridad digital", categoria.nombreCategoria());
    }

    @Test
    @DisplayName("Crear: no se repite el nombre aunque cambien las mayúsculas")
    void crearNoRepiteElNombre() {
        when(categoriaRepository.existsByNombreCategoriaIgnoreCase("multimedia")).thenReturn(true);

        DatoDuplicadoException error = assertThrows(DatoDuplicadoException.class,
                () -> categoriaService.registrarCategoria(new CategoriaFormulario("MULTIMEDIA")));

        assertEquals("nombreCategoria", error.getCampo());
    }

    @Test
    @DisplayName("Eliminar: una categoría con guías no se borra")
    void eliminarConGuias() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(crearCategoria(1, "comunicación")));
        when(guiaRepository.existsByCategoriaIdCategoria(1)).thenReturn(true);

        assertThrows(OperacionNoPermitidaException.class, () -> categoriaService.eliminarCategoria(1));
        verify(categoriaRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Eliminar: una categoría vacía se borra")
    void eliminarSinGuias() {
        Categoria categoria = crearCategoria(4, "seguridad");
        when(categoriaRepository.findById(4)).thenReturn(Optional.of(categoria));

        categoriaService.eliminarCategoria(4);

        verify(categoriaRepository).delete(categoria);
    }

    @Test
    @DisplayName("Consultar: una categoría que no existe responde con el id en el mensaje")
    void categoriaInexistente() {
        when(categoriaRepository.findById(99)).thenReturn(Optional.empty());

        RecursoNoEncontradoException error = assertThrows(RecursoNoEncontradoException.class,
                () -> categoriaService.obtenerCategoriaParaApi(99));

        assertEquals("No existe una categoría con el id 99.", error.getMessage());
    }

    private Categoria crearCategoria(int id, String nombre) {
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(id);
        categoria.setNombreCategoria(nombre);
        return categoria;
    }
}
