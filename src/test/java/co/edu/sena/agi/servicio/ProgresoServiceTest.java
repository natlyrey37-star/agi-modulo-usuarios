package co.edu.sena.agi.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.edu.sena.agi.dto.ProgresoDto;
import co.edu.sena.agi.dto.ResumenProgresoDto;
import co.edu.sena.agi.excepcion.RecursoNoEncontradoException;
import co.edu.sena.agi.modelo.Categoria;
import co.edu.sena.agi.modelo.EstadoProgreso;
import co.edu.sena.agi.modelo.Guia;
import co.edu.sena.agi.modelo.Progreso;
import co.edu.sena.agi.modelo.Usuario;
import co.edu.sena.agi.repositorio.ProgresoRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de las reglas del avance en las guías (versión 6.0).
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@DisplayName("Reglas de negocio del progreso")
class ProgresoServiceTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 11);
    private static final ZoneId ZONA_BOGOTA = ZoneId.of("America/Bogota");

    private ProgresoRepository progresoRepository;
    private UsuarioService usuarioService;
    private GuiaService guiaService;
    private ProgresoService progresoService;
    private Guia guia;

    @BeforeEach
    void prepararServicio() {
        progresoRepository = mock(ProgresoRepository.class);
        usuarioService = mock(UsuarioService.class);
        guiaService = mock(GuiaService.class);
        Clock reloj = Clock.fixed(HOY.atStartOfDay(ZONA_BOGOTA).toInstant(), ZONA_BOGOTA);
        progresoService = new ProgresoService(progresoRepository, usuarioService, guiaService, reloj);

        Categoria categoria = new Categoria();
        categoria.setIdCategoria(2);
        categoria.setNombreCategoria("multimedia");
        guia = new Guia();
        guia.setIdGuia(2);
        guia.setTitulo("Tomar una foto");
        guia.setCategoria(categoria);

        when(progresoRepository.save(any(Progreso.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    @Test
    @DisplayName("La primera vez que la persona abre una guía se crea el registro con la fecha de hoy")
    void primerAvanceCreaElRegistro() {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(2);
        when(progresoRepository.findByUsuarioIdUsuarioAndGuiaIdGuia(2, 2)).thenReturn(Optional.empty());
        when(guiaService.buscarGuiaPorId(2)).thenReturn(guia);
        when(usuarioService.buscarUsuarioPorId(2)).thenReturn(usuario);

        ProgresoDto avance = progresoService.registrarAvance(2, 2, EstadoProgreso.EN_CURSO);

        assertEquals("en curso", avance.estado());
        assertEquals("Tomar una foto", avance.tituloGuia());
        assertEquals(HOY, avance.fecha());
    }

    @Test
    @DisplayName("Si ya había avance, se actualiza el mismo registro (no se duplica)")
    void avanceExistenteSeActualiza() {
        Progreso existente = new Progreso();
        existente.setIdProgreso(9);
        existente.setGuia(guia);
        existente.setEstado(EstadoProgreso.EN_CURSO);
        existente.setFecha(LocalDate.of(2026, 12, 5));
        when(progresoRepository.findByUsuarioIdUsuarioAndGuiaIdGuia(2, 2)).thenReturn(Optional.of(existente));

        ProgresoDto avance = progresoService.registrarAvance(2, 2, EstadoProgreso.COMPLETADA);

        assertEquals(9, avance.idProgreso());
        assertEquals("completada", avance.estado());
        assertEquals(HOY, avance.fecha());
        verify(guiaService, never()).buscarGuiaPorId(any());
    }

    @Test
    @DisplayName("El resumen cuenta las guías sin empezar y redondea el porcentaje")
    void resumenCalculaElPorcentaje() {
        when(guiaService.contarGuias()).thenReturn(3L);
        when(progresoRepository.countByUsuarioIdUsuarioAndEstado(2, EstadoProgreso.COMPLETADA)).thenReturn(1L);
        when(progresoRepository.countByUsuarioIdUsuarioAndEstado(2, EstadoProgreso.EN_CURSO)).thenReturn(1L);

        ResumenProgresoDto resumen = progresoService.obtenerResumen(2);

        assertEquals(1, resumen.sinEmpezar());
        assertEquals(33, resumen.porcentajeAvance());
    }

    @Test
    @DisplayName("Sin guías en el catálogo el porcentaje es 0 (no divide por cero)")
    void resumenSinGuias() {
        assertEquals(0, ResumenProgresoDto.calcular(0, 0, 0).porcentajeAvance());
    }

    @Test
    @DisplayName("Reiniciar una guía que no tiene avance responde que no existe")
    void reiniciarSinAvance() {
        when(progresoRepository.findByUsuarioIdUsuarioAndGuiaIdGuia(2, 3)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> progresoService.reiniciarProgreso(2, 3));
        verify(progresoRepository, never()).delete(any());
    }
}
