package co.edu.sena.agi.servicio;

import co.edu.sena.agi.dto.PasoDto;
import co.edu.sena.agi.dto.PasoFormulario;
import co.edu.sena.agi.excepcion.DatoDuplicadoException;
import co.edu.sena.agi.excepcion.RecursoNoEncontradoException;
import co.edu.sena.agi.modelo.Guia;
import co.edu.sena.agi.modelo.Paso;
import co.edu.sena.agi.repositorio.PasoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio de los pasos de cada guía.
 * Regla propia del módulo: dentro de una misma guía no se repite el número de paso.
 * Versión 6.0: consultas en el formato de la API para el servicio web de pasos.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@Service
@Transactional(readOnly = true)
public class PasoService {

    private final PasoRepository pasoRepository;
    private final GuiaService guiaService;

    /**
     * @param pasoRepository acceso a la tabla paso
     * @param guiaService    consulta de la guía a la que pertenece el paso
     */
    public PasoService(PasoRepository pasoRepository, GuiaService guiaService) {
        this.pasoRepository = pasoRepository;
        this.guiaService = guiaService;
    }

    /**
     * Busca un paso y verifica que pertenezca a la guía de la URL.
     *
     * @param idGuia id de la guía
     * @param idPaso id del paso
     * @return paso encontrado
     */
    public Paso buscarPaso(Integer idGuia, Integer idPaso) {
        return pasoRepository.findByIdPasoAndGuiaIdGuia(idPaso, idGuia)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El paso solicitado no existe en esta guía."));
    }

    /**
     * Pasos de una guía en el formato de la API.
     *
     * @param idGuia id de la guía
     * @return pasos ordenados por número
     * @throws RecursoNoEncontradoException si la guía no existe
     */
    public List<PasoDto> listarPasosParaApi(Integer idGuia) {
        // Se busca la guía primero para responder 404 si no existe, en vez de una lista vacía
        guiaService.buscarGuiaPorId(idGuia);
        return pasoRepository.findByGuiaIdGuiaOrderByNumeroPasoAsc(idGuia).stream()
                .map(PasoDto::desdeEntidad)
                .toList();
    }

    /**
     * Un paso de una guía en el formato de la API.
     *
     * @param idGuia id de la guía
     * @param idPaso id del paso
     * @return paso encontrado
     */
    public PasoDto obtenerPasoParaApi(Integer idGuia, Integer idPaso) {
        return PasoDto.desdeEntidad(buscarPaso(idGuia, idPaso));
    }

    /**
     * Propone el número del siguiente paso: el mayor número actual más uno.
     *
     * @param guia guía con sus pasos
     * @return número sugerido para el formulario
     */
    public int sugerirNumeroPaso(Guia guia) {
        return guia.getPasos().stream()
                .mapToInt(Paso::getNumeroPaso)
                .max()
                .orElse(0) + 1;
    }

    /**
     * @return cantidad total de pasos registrados (para el panel)
     */
    public long contarPasos() {
        return pasoRepository.count();
    }

    /**
     * Agrega un paso a una guía.
     *
     * @param idGuia     id de la guía
     * @param formulario datos ya validados
     * @return paso guardado
     * @throws DatoDuplicadoException si la guía ya tiene un paso con ese número
     */
    @Transactional
    public Paso registrarPaso(Integer idGuia, PasoFormulario formulario) {
        Guia guia = guiaService.buscarGuiaPorId(idGuia);
        if (pasoRepository.existsByGuiaIdGuiaAndNumeroPaso(idGuia, formulario.getNumeroPaso())) {
            throw numeroRepetido(formulario.getNumeroPaso());
        }

        Paso paso = new Paso();
        copiarDatos(formulario, paso);
        guia.agregarPaso(paso);
        return pasoRepository.save(paso);
    }

    /**
     * Actualiza un paso existente.
     *
     * @param idGuia     id de la guía
     * @param idPaso     id del paso
     * @param formulario datos ya validados
     * @return paso actualizado
     */
    @Transactional
    public Paso actualizarPaso(Integer idGuia, Integer idPaso, PasoFormulario formulario) {
        Paso paso = buscarPaso(idGuia, idPaso);
        if (pasoRepository.existsByGuiaIdGuiaAndNumeroPasoAndIdPasoNot(idGuia, formulario.getNumeroPaso(), idPaso)) {
            throw numeroRepetido(formulario.getNumeroPaso());
        }

        copiarDatos(formulario, paso);
        return pasoRepository.save(paso);
    }

    /**
     * Elimina un paso de la guía.
     *
     * @param idGuia id de la guía
     * @param idPaso id del paso
     */
    @Transactional
    public void eliminarPaso(Integer idGuia, Integer idPaso) {
        Paso paso = buscarPaso(idGuia, idPaso);
        // Se retira también de la lista de la guía para que la colección quede al día
        paso.getGuia().getPasos().remove(paso);
        pasoRepository.delete(paso);
    }

    /** Pasa los datos del formulario a la entidad, sin espacios sobrantes. */
    private void copiarDatos(PasoFormulario formulario, Paso paso) {
        paso.setNumeroPaso(formulario.getNumeroPaso());
        paso.setTituloPaso(formulario.getTituloPaso().trim());
        paso.setInstruccion(formulario.getInstruccion().trim());
    }

    /** Crea el error que se muestra junto al campo número del paso. */
    private DatoDuplicadoException numeroRepetido(Integer numeroPaso) {
        return new DatoDuplicadoException("numeroPaso",
                "Esta guía ya tiene un paso con el número " + numeroPaso + ".");
    }
}
