package co.edu.sena.agi.api;

import static co.edu.sena.agi.api.SesionesPrueba.ADMINISTRADOR;
import static co.edu.sena.agi.api.SesionesPrueba.USUARIO;
import static co.edu.sena.agi.api.SesionesPrueba.conSesion;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.sena.agi.dto.GuiaDetalleDto;
import co.edu.sena.agi.dto.GuiaFormulario;
import co.edu.sena.agi.excepcion.RecursoNoEncontradoException;
import co.edu.sena.agi.servicio.GuiaService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas de los servicios web de administración de guías (crear, actualizar y eliminar).
 * Las consultas públicas se prueban en {@link GuiaApiControllerTest}.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@DisplayName("Servicio web de guías (administración)")
class GuiaApiAdministracionTest {

    private static final String GUIA_NUEVA = """
            {"titulo": "Enviar un mensaje por WhatsApp",
             "descripcion": "Aprende a escribirle a un familiar.", "idCategoria": 1}
            """;

    private GuiaService guiaService;
    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        guiaService = mock(GuiaService.class);
        mockMvc = SesionesPrueba.crearMockMvc(new GuiaApiController(guiaService));
    }

    @Test
    @DisplayName("POST /api/guias como administrador crea la guía y responde 201 con Location")
    void crearGuiaResponde201() throws Exception {
        when(guiaService.registrarGuiaParaApi(any(GuiaFormulario.class))).thenReturn(new GuiaDetalleDto(4,
                "Enviar un mensaje por WhatsApp", "Aprende a escribirle a un familiar.", 1, "comunicación", List.of()));

        mockMvc.perform(conSesion(post("/api/guias"), ADMINISTRADOR)
                        .contentType(MediaType.APPLICATION_JSON).content(GUIA_NUEVA))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/guias/4")))
                .andExpect(jsonPath("$.idGuia").value(4))
                .andExpect(jsonPath("$.categoria").value("comunicación"));
    }

    @Test
    @DisplayName("POST /api/guias con el rol usuario responde 403 y no guarda nada")
    void crearGuiaConRolUsuarioResponde403() throws Exception {
        mockMvc.perform(conSesion(post("/api/guias"), USUARIO)
                        .contentType(MediaType.APPLICATION_JSON).content(GUIA_NUEVA))
                .andExpect(status().isForbidden());
        verify(guiaService, never()).registrarGuiaParaApi(any());
    }

    @Test
    @DisplayName("POST /api/guias sin título ni categoría responde 400")
    void crearGuiaInvalidaResponde400() throws Exception {
        mockMvc.perform(conSesion(post("/api/guias"), ADMINISTRADOR)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"titulo\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.titulo").value("Escriba el título de la guía."))
                .andExpect(jsonPath("$.errores.idCategoria").value("Seleccione una categoría."));
    }

    @Test
    @DisplayName("POST /api/guias con una categoría que no existe responde 404")
    void crearGuiaConCategoriaInexistente() throws Exception {
        when(guiaService.registrarGuiaParaApi(any(GuiaFormulario.class)))
                .thenThrow(new RecursoNoEncontradoException("La categoría seleccionada no existe."));

        mockMvc.perform(conSesion(post("/api/guias"), ADMINISTRADOR)
                        .contentType(MediaType.APPLICATION_JSON).content(GUIA_NUEVA))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/guias/4 actualiza la guía y responde 200")
    void actualizarGuiaResponde200() throws Exception {
        when(guiaService.actualizarGuiaParaApi(eq(4), any(GuiaFormulario.class))).thenReturn(new GuiaDetalleDto(4,
                "Enviar un mensaje por WhatsApp", "Aprende a escribirle a un familiar.", 1, "comunicación", List.of()));

        mockMvc.perform(conSesion(put("/api/guias/4"), ADMINISTRADOR)
                        .contentType(MediaType.APPLICATION_JSON).content(GUIA_NUEVA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Enviar un mensaje por WhatsApp"));
    }

    @Test
    @DisplayName("DELETE /api/guias/4 responde 204")
    void eliminarGuiaResponde204() throws Exception {
        mockMvc.perform(conSesion(delete("/api/guias/4"), ADMINISTRADOR))
                .andExpect(status().isNoContent());
        verify(guiaService).eliminarGuia(4);
    }
}
