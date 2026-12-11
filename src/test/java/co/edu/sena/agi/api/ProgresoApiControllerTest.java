package co.edu.sena.agi.api;

import static co.edu.sena.agi.api.SesionesPrueba.ADMINISTRADOR;
import static co.edu.sena.agi.api.SesionesPrueba.USUARIO;
import static co.edu.sena.agi.api.SesionesPrueba.conSesion;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.sena.agi.dto.ProgresoDto;
import co.edu.sena.agi.dto.ResumenProgresoDto;
import co.edu.sena.agi.excepcion.RecursoNoEncontradoException;
import co.edu.sena.agi.servicio.ProgresoService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas del servicio web de progreso de la persona conectada.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@DisplayName("Servicio web de progreso")
class ProgresoApiControllerTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 11);

    private ProgresoService progresoService;
    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        progresoService = mock(ProgresoService.class);
        mockMvc = SesionesPrueba.crearMockMvc(new ProgresoApiController(progresoService));
    }

    @Test
    @DisplayName("Sin sesión responde 401")
    void sinSesionResponde401() throws Exception {
        mockMvc.perform(get("/api/progreso"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Inicie sesión para usar este servicio."));
    }

    @Test
    @DisplayName("GET /api/progreso devuelve solo el avance de la persona conectada")
    void listarProgresoDeLaSesion() throws Exception {
        when(progresoService.listarProgreso(2)).thenReturn(List.of(
                new ProgresoDto(1, 1, "Hacer una llamada", "comunicación", "completada", HOY)));

        mockMvc.perform(conSesion(get("/api/progreso"), USUARIO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].tituloGuia").value("Hacer una llamada"));
        // El id sale de la sesión (Luis = 2), nunca de la URL
        verify(progresoService).listarProgreso(2);
    }

    @Test
    @DisplayName("GET /api/progreso/resumen calcula el porcentaje de avance")
    void resumenDeProgreso() throws Exception {
        when(progresoService.obtenerResumen(2)).thenReturn(ResumenProgresoDto.calcular(3, 2, 1));

        mockMvc.perform(conSesion(get("/api/progreso/resumen"), USUARIO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalGuias").value(3))
                .andExpect(jsonPath("$.completadas").value(2))
                .andExpect(jsonPath("$.sinEmpezar").value(0))
                .andExpect(jsonPath("$.porcentajeAvance").value(67));
    }

    @Test
    @DisplayName("PUT /api/progreso/guias/3 guarda la guía como completada")
    void registrarGuiaCompletada() throws Exception {
        when(progresoService.registrarAvance(2, 3, "completada"))
                .thenReturn(new ProgresoDto(7, 3, "Navegar por internet", "conectividad", "completada", HOY));

        mockMvc.perform(conSesion(put("/api/progreso/guias/3"), USUARIO)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\": \"completada\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("completada"))
                .andExpect(jsonPath("$.idGuia").value(3));
    }

    @Test
    @DisplayName("El administrador también puede registrar su propio avance")
    void administradorRegistraSuAvance() throws Exception {
        when(progresoService.registrarAvance(1, 1, "en curso"))
                .thenReturn(new ProgresoDto(8, 1, "Hacer una llamada", "comunicación", "en curso", HOY));

        mockMvc.perform(conSesion(put("/api/progreso/guias/1"), ADMINISTRADOR)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\": \"en curso\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT con un estado que no existe responde 400 y no guarda nada")
    void estadoInvalidoResponde400() throws Exception {
        mockMvc.perform(conSesion(put("/api/progreso/guias/3"), USUARIO)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\": \"terminada\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.estado").value("El estado debe ser pendiente, en curso o completada."));
        verify(progresoService, never()).registrarAvance(anyInt(), anyInt(), anyString());
    }

    @Test
    @DisplayName("PUT con una guía que no existe responde 404")
    void guiaInexistenteResponde404() throws Exception {
        when(progresoService.registrarAvance(2, 99, "en curso"))
                .thenThrow(new RecursoNoEncontradoException("No existe una guía con el id 99."));

        mockMvc.perform(conSesion(put("/api/progreso/guias/99"), USUARIO)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\": \"en curso\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT con el cuerpo en texto plano responde 415")
    void cuerpoSinJsonResponde415() throws Exception {
        mockMvc.perform(conSesion(put("/api/progreso/guias/3"), USUARIO)
                        .contentType(MediaType.TEXT_PLAIN).content("completada"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.title").value("Formato no soportado"));
    }

    @Test
    @DisplayName("DELETE reinicia la guía (204) y responde 404 si no había avance")
    void reiniciarProgreso() throws Exception {
        mockMvc.perform(conSesion(delete("/api/progreso/guias/1"), USUARIO))
                .andExpect(status().isNoContent());
        verify(progresoService).reiniciarProgreso(2, 1);

        doThrow(new RecursoNoEncontradoException("No hay avance registrado en la guía 3."))
                .when(progresoService).reiniciarProgreso(2, 3);
        mockMvc.perform(conSesion(delete("/api/progreso/guias/3"), USUARIO))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No hay avance registrado en la guía 3."));
    }
}
