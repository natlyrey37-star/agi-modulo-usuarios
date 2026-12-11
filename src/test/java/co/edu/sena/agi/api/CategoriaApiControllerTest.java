package co.edu.sena.agi.api;

import static co.edu.sena.agi.api.SesionesPrueba.ADMINISTRADOR;
import static co.edu.sena.agi.api.SesionesPrueba.USUARIO;
import static co.edu.sena.agi.api.SesionesPrueba.conSesion;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.sena.agi.dto.CategoriaDto;
import co.edu.sena.agi.dto.CategoriaFormulario;
import co.edu.sena.agi.excepcion.DatoDuplicadoException;
import co.edu.sena.agi.excepcion.OperacionNoPermitidaException;
import co.edu.sena.agi.servicio.CategoriaService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas del servicio web de categorías.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@DisplayName("Servicio web de categorías")
class CategoriaApiControllerTest {

    private CategoriaService categoriaService;
    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        categoriaService = mock(CategoriaService.class);
        mockMvc = SesionesPrueba.crearMockMvc(new CategoriaApiController(categoriaService));
    }

    @Test
    @DisplayName("GET /api/categorias es público: responde sin haber iniciado sesión")
    void listarEsPublico() throws Exception {
        when(categoriaService.listarCategoriasParaApi()).thenReturn(List.of(
                new CategoriaDto(1, "comunicación"), new CategoriaDto(3, "conectividad")));

        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nombreCategoria").value("comunicación"));
    }

    @Test
    @DisplayName("POST sin sesión responde 401")
    void crearSinSesionResponde401() throws Exception {
        mockMvc.perform(post("/api/categorias").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreCategoria\": \"seguridad\"}"))
                .andExpect(status().isUnauthorized());
        verify(categoriaService, never()).registrarCategoria(any());
    }

    @Test
    @DisplayName("POST con el rol usuario responde 403")
    void crearConRolUsuarioResponde403() throws Exception {
        mockMvc.perform(conSesion(post("/api/categorias"), USUARIO).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreCategoria\": \"seguridad\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST con el rol administrador crea la categoría y responde 201")
    void crearCategoriaResponde201() throws Exception {
        when(categoriaService.registrarCategoria(new CategoriaFormulario("Seguridad")))
                .thenReturn(new CategoriaDto(4, "seguridad"));

        mockMvc.perform(conSesion(post("/api/categorias"), ADMINISTRADOR).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreCategoria\": \"Seguridad\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/categorias/4")))
                .andExpect(jsonPath("$.nombreCategoria").value("seguridad"));
    }

    @Test
    @DisplayName("POST con el nombre vacío o con números responde 400")
    void crearCategoriaInvalidaResponde400() throws Exception {
        mockMvc.perform(conSesion(post("/api/categorias"), ADMINISTRADOR).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreCategoria\": \"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombreCategoria").value("Escriba el nombre de la categoría."));

        mockMvc.perform(conSesion(post("/api/categorias"), ADMINISTRADOR).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreCategoria\": \"categoria 2\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombreCategoria")
                        .value("El nombre de la categoría solo puede tener letras y espacios."));
    }

    @Test
    @DisplayName("PUT con un nombre que ya existe responde 409")
    void renombrarRepetidoResponde409() throws Exception {
        when(categoriaService.actualizarCategoria(eq(3), any(CategoriaFormulario.class)))
                .thenThrow(new DatoDuplicadoException("nombreCategoria", "Ya existe una categoría con ese nombre."));

        mockMvc.perform(conSesion(put("/api/categorias/3"), ADMINISTRADOR).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreCategoria\": \"multimedia\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errores.nombreCategoria").value("Ya existe una categoría con ese nombre."));
    }

    @Test
    @DisplayName("DELETE de una categoría con guías responde 409")
    void eliminarConGuiasResponde409() throws Exception {
        doThrow(new OperacionNoPermitidaException("No se puede eliminar la categoría porque tiene guías."))
                .when(categoriaService).eliminarCategoria(1);

        mockMvc.perform(conSesion(delete("/api/categorias/1"), ADMINISTRADOR))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Operación no permitida"));
    }

    @Test
    @DisplayName("DELETE de una categoría vacía responde 204")
    void eliminarCategoriaResponde204() throws Exception {
        mockMvc.perform(conSesion(delete("/api/categorias/4"), ADMINISTRADOR))
                .andExpect(status().isNoContent());
        verify(categoriaService).eliminarCategoria(4);
    }
}
