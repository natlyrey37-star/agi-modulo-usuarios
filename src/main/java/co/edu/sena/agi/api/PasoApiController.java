package co.edu.sena.agi.api;

import co.edu.sena.agi.dto.PasoDto;
import co.edu.sena.agi.dto.PasoFormulario;
import co.edu.sena.agi.modelo.Paso;
import co.edu.sena.agi.seguridad.RequiereAdministrador;
import co.edu.sena.agi.servicio.PasoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Servicio web de los pasos de una guía. Los pasos siempre se piden dentro de su guía,
 * por eso la ruta incluye el id de la guía.
 * <ul>
 *   <li>GET    /api/guias/{idGuia}/pasos            : pasos en orden (público).</li>
 *   <li>GET    /api/guias/{idGuia}/pasos/{idPaso}   : un paso (público).</li>
 *   <li>POST   /api/guias/{idGuia}/pasos            : agrega un paso (administrador).</li>
 *   <li>PUT    /api/guias/{idGuia}/pasos/{idPaso}   : actualiza un paso (administrador).</li>
 *   <li>DELETE /api/guias/{idGuia}/pasos/{idPaso}   : elimina un paso (administrador).</li>
 * </ul>
 * Regla reutilizada de la versión 3.0: en una guía no se repite el número de paso (409).
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@RestController
@RequestMapping("/api/guias/{idGuia}/pasos")
public class PasoApiController {

    private final PasoService pasoService;

    /**
     * @param pasoService servicio de pasos
     */
    public PasoApiController(PasoService pasoService) {
        this.pasoService = pasoService;
    }

    /**
     * @param idGuia id de la guía
     * @return pasos ordenados por número, o 404 si la guía no existe
     */
    @GetMapping
    public List<PasoDto> listarPasos(@PathVariable("idGuia") Integer idGuia) {
        return pasoService.listarPasosParaApi(idGuia);
    }

    /**
     * @param idGuia id de la guía
     * @param idPaso id del paso
     * @return el paso, o 404 si no existe en esa guía
     */
    @GetMapping("/{idPaso}")
    public PasoDto obtenerPaso(@PathVariable("idGuia") Integer idGuia, @PathVariable("idPaso") Integer idPaso) {
        return pasoService.obtenerPasoParaApi(idGuia, idPaso);
    }

    /**
     * @param idGuia     id de la guía
     * @param formulario numeroPaso, tituloPaso e instruccion en JSON
     * @return 201 con el paso y el encabezado Location, 400, 404 o 409 si el número ya existe
     */
    @PostMapping
    @RequiereAdministrador
    public ResponseEntity<PasoDto> crearPaso(@PathVariable("idGuia") Integer idGuia,
                                             @Valid @RequestBody PasoFormulario formulario) {
        Paso paso = pasoService.registrarPaso(idGuia, formulario);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{idPaso}").buildAndExpand(paso.getIdPaso()).toUri();
        return ResponseEntity.created(ubicacion).body(PasoDto.desdeEntidad(paso));
    }

    /**
     * @param idGuia     id de la guía
     * @param idPaso     id del paso
     * @param formulario datos nuevos en JSON
     * @return 200 con el paso actualizado, 400, 404 o 409
     */
    @PutMapping("/{idPaso}")
    @RequiereAdministrador
    public PasoDto actualizarPaso(@PathVariable("idGuia") Integer idGuia, @PathVariable("idPaso") Integer idPaso,
                                  @Valid @RequestBody PasoFormulario formulario) {
        return PasoDto.desdeEntidad(pasoService.actualizarPaso(idGuia, idPaso, formulario));
    }

    /**
     * @param idGuia id de la guía
     * @param idPaso id del paso
     * @return 204 sin contenido o 404 si no existe
     */
    @DeleteMapping("/{idPaso}")
    @RequiereAdministrador
    public ResponseEntity<Void> eliminarPaso(@PathVariable("idGuia") Integer idGuia,
                                             @PathVariable("idPaso") Integer idPaso) {
        pasoService.eliminarPaso(idGuia, idPaso);
        return ResponseEntity.noContent().build();
    }
}
