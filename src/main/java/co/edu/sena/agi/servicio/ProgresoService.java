package co.edu.sena.agi.servicio;

import co.edu.sena.agi.dto.ProgresoDto;
import co.edu.sena.agi.dto.ResumenProgresoDto;
import co.edu.sena.agi.excepcion.RecursoNoEncontradoException;
import co.edu.sena.agi.modelo.EstadoProgreso;
import co.edu.sena.agi.modelo.Guia;
import co.edu.sena.agi.modelo.Progreso;
import co.edu.sena.agi.repositorio.ProgresoRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio del avance de cada persona en las guías (tabla progreso).
 * <p>
 * Es la característica central de AGI: saber qué guías ya aprendió la persona adulta mayor
 * y cuáles le faltan. Cada persona tiene como máximo un registro por guía; al cambiar el
 * estado se actualiza ese mismo registro y su fecha.
 * </p>
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@Service
@Transactional(readOnly = true)
public class ProgresoService {

    private final ProgresoRepository progresoRepository;
    private final UsuarioService usuarioService;
    private final GuiaService guiaService;
    private final Clock reloj;

    /**
     * Constructor que usa Spring: la fecha se toma del reloj del sistema.
     *
     * @param progresoRepository acceso a la tabla progreso
     * @param usuarioService     consulta de usuarios
     * @param guiaService        consulta de guías
     */
    @Autowired
    public ProgresoService(ProgresoRepository progresoRepository, UsuarioService usuarioService,
                           GuiaService guiaService) {
        this(progresoRepository, usuarioService, guiaService, Clock.systemDefaultZone());
    }

    /**
     * Constructor para las pruebas: permite fijar la fecha de "hoy".
     *
     * @param progresoRepository acceso a la tabla progreso
     * @param usuarioService     consulta de usuarios
     * @param guiaService        consulta de guías
     * @param reloj              reloj del que se toma la fecha
     */
    ProgresoService(ProgresoRepository progresoRepository, UsuarioService usuarioService,
                    GuiaService guiaService, Clock reloj) {
        this.progresoRepository = progresoRepository;
        this.usuarioService = usuarioService;
        this.guiaService = guiaService;
        this.reloj = reloj;
    }

    /**
     * Avance de una persona en todas las guías que ha abierto.
     *
     * @param idUsuario id de la persona
     * @return registros de avance, del más reciente al más antiguo
     */
    public List<ProgresoDto> listarProgreso(Integer idUsuario) {
        return progresoRepository.findByUsuarioIdUsuarioOrderByFechaDescIdProgresoDesc(idUsuario).stream()
                .map(ProgresoDto::desdeEntidad)
                .toList();
    }

    /**
     * Avance de una persona en una guía.
     *
     * @param idUsuario id de la persona
     * @param idGuia    id de la guía
     * @return avance en esa guía
     * @throws RecursoNoEncontradoException si la persona todavía no abre la guía
     */
    public ProgresoDto obtenerProgreso(Integer idUsuario, Integer idGuia) {
        return ProgresoDto.desdeEntidad(buscarProgreso(idUsuario, idGuia));
    }

    /**
     * Resumen para el panel: cuántas guías terminó la persona sobre el total del catálogo.
     *
     * @param idUsuario id de la persona
     * @return conteos y porcentaje de avance
     */
    public ResumenProgresoDto obtenerResumen(Integer idUsuario) {
        long totalGuias = guiaService.contarGuias();
        long completadas = progresoRepository.countByUsuarioIdUsuarioAndEstado(idUsuario, EstadoProgreso.COMPLETADA);
        long enCurso = progresoRepository.countByUsuarioIdUsuarioAndEstado(idUsuario, EstadoProgreso.EN_CURSO);
        return ResumenProgresoDto.calcular(totalGuias, completadas, enCurso);
    }

    /**
     * Guarda el estado de una persona en una guía: si no tenía registro lo crea; si ya lo
     * tenía, cambia el estado y la fecha.
     *
     * @param idUsuario id de la persona
     * @param idGuia    id de la guía
     * @param estado    "pendiente", "en curso" o "completada" (ya validado)
     * @return avance guardado
     * @throws RecursoNoEncontradoException si la guía no existe
     */
    @Transactional
    public ProgresoDto registrarAvance(Integer idUsuario, Integer idGuia, String estado) {
        Progreso progreso = progresoRepository.findByUsuarioIdUsuarioAndGuiaIdGuia(idUsuario, idGuia)
                .orElseGet(() -> crearProgreso(idUsuario, idGuia));
        progreso.setEstado(estado);
        progreso.setFecha(LocalDate.now(reloj));
        return ProgresoDto.desdeEntidad(progresoRepository.save(progreso));
    }

    /**
     * Borra el avance de una persona en una guía, para que pueda empezarla de nuevo.
     *
     * @param idUsuario id de la persona
     * @param idGuia    id de la guía
     * @throws RecursoNoEncontradoException si no había avance registrado
     */
    @Transactional
    public void reiniciarProgreso(Integer idUsuario, Integer idGuia) {
        progresoRepository.delete(buscarProgreso(idUsuario, idGuia));
    }

    /** Crea el registro la primera vez que la persona abre la guía. */
    private Progreso crearProgreso(Integer idUsuario, Integer idGuia) {
        Guia guia = guiaService.buscarGuiaPorId(idGuia);
        Progreso progreso = new Progreso();
        progreso.setUsuario(usuarioService.buscarUsuarioPorId(idUsuario));
        progreso.setGuia(guia);
        return progreso;
    }

    /** Busca el avance; si no existe responde con un mensaje claro (404). */
    private Progreso buscarProgreso(Integer idUsuario, Integer idGuia) {
        return progresoRepository.findByUsuarioIdUsuarioAndGuiaIdGuia(idUsuario, idGuia)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No hay avance registrado en la guía " + idGuia + "."));
    }
}
