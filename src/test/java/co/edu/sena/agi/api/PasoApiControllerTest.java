package co.edu.sena.agi.api;

import static co.edu.sena.agi.api.SesionesPrueba.ADMINISTRADOR;
import static co.edu.sena.agi.api.SesionesPrueba.conSesion;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.sena.agi.dto.PasoDto;
import co.edu.sena.agi.dto.PasoFormulario;
import co.edu.sena.agi.excepcion.DatoDuplicadoException;
import co.edu.sena.agi.excepcion.RecursoNoEncontradoException;
import co.edu.sena.agi.modelo.Paso;
import co.edu.sena.agi.servicio.PasoService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas del servicio web de pasos de una guía.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@DisplayName("Servicio web de pasos")
class PasoApiControllerTest {

    private static final String PASO_NUEVO = """
            {"numeroPaso": 5, "tituloPaso": "Cuelgue la llamada",
             "instruccion": "Toque el botón rojo cuando termine de hablar."}
            """;

    private PasoService pasoService;
    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        pasoService = mock(PasoService.class);
        mockMvc = SesionesPrueba.crearMockMvc(new PasoApiController(pasoService));
    }

    @Test
    @DisplayName("GET /api/guias/1/pasos es público y devuelve los pasos en orden")
    void listarPasos() throws Exception {
        when(pasoService.listarPasosParaApi(1)).thenReturn(List.of(
                new PasoDto(1, 1, "Abra la aplicación Teléfono", "Busque el ícono verde."),
                new PasoDto(2, 2, "Marque el número", "Toque los números.")));

        mockMvc.perform(get("/api/guias/1/pasos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].idPaso").value(1))
                .andExpect(jsonPath("$[1].numeroPaso").value(2));
    }

    @Test
    @DisplayName("GET /api/guias/99/pasos responde 404 si la guía no existe")
    void pasosDeGuiaInexistente() throws Exception {
        when(pasoService.listarPasosParaApi(99))
                .thenThrow(new RecursoNoEncontradoException("No existe una guía con el id 99."));

        mockMvc.perform(get("/api/guias/99/pasos"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST agrega el paso y responde 201 con Location")
    void crearPasoResponde201() throws Exception {
        Paso paso = new Paso();
        paso.setIdPaso(13);
        paso.setNumeroPaso(5);
        paso.setTituloPaso("Cuelgue la llamada");
        paso.setInstruccion("Toque el botón rojo cuando termine de hablar.");
        when(pasoService.registrarPaso(eq(1), any(PasoFormulario.class))).thenReturn(paso);

        mockMvc.perform(conSesion(post("/api/guias/1/pasos"), ADMINISTRADOR)
                        .contentType(MediaType.APPLICATION_JSON).content(PASO_NUEVO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/guias/1/pasos/13")))
                .andExpect(jsonPath("$.tituloPaso").value("Cuelgue la llamada"));
    }

    @Test
    @DisplayName("POST con un número de paso repetido responde 409")
    void crearPasoRepetidoResponde409() throws Exception {
        when(pasoService.registrarPaso(eq(1), any(PasoFormulario.class)))
                .thenThrow(new DatoDuplicadoException("numeroPaso", "Esta guía ya tiene un paso con el número 5."));

        mockMvc.perform(conSesion(post("/api/guias/1/pasos"), ADMINISTRADOR)
                        .contentType(MediaType.APPLICATION_JSON).content(PASO_NUEVO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errores.numeroPaso").value("Esta guía ya tiene un paso con el número 5."));
    }

    @Test
    @DisplayName("PUT con el número 0 y sin instrucción responde 400")
    void actualizarPasoInvalidoResponde400() throws Exception {
        mockMvc.perform(conSesion(put("/api/guias/1/pasos/4"), ADMINISTRADOR)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroPaso\": 0, \"tituloPaso\": \"Termine\", \"instruccion\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.numeroPaso").value("El número del paso debe ser mayor que cero."))
                .andExpect(jsonPath("$.errores.instruccion").value("Escriba la instrucción del paso."));
    }

    @Test
    @DisplayName("DELETE elimina el paso y responde 204")
    void eliminarPasoResponde204() throws Exception {
        mockMvc.perform(conSesion(delete("/api/guias/1/pasos/4"), ADMINISTRADOR))
                .andExpect(status().isNoContent());
        verify(pasoService).eliminarPaso(1, 4);
    }

    @Test
    @DisplayName("DELETE sin sesión responde 401")
    void eliminarSinSesionResponde401() throws Exception {
        mockMvc.perform(delete("/api/guias/1/pasos/4"))
                .andExpect(status().isUnauthorized());
    }
}
