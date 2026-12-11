package co.edu.sena.agi.api;

import co.edu.sena.agi.dto.GuiaDetalleDto;
import co.edu.sena.agi.dto.GuiaFormulario;
import co.edu.sena.agi.dto.GuiaResumenDto;
import co.edu.sena.agi.seguridad.RequiereAdministrador;
import co.edu.sena.agi.servicio.GuiaService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Servicio web de guías: lo consume el front-end en React y lo puede usar cualquier
 * aplicación móvil. {@code @RestController} convierte automáticamente las respuestas en JSON.
 * <ul>
 *   <li>GET    /api/guias                 : catálogo de guías (público).</li>
 *   <li>GET    /api/guias?categoria=N     : guías de una categoría (público).</li>
 *   <li>GET    /api/guias/{id}            : una guía con sus pasos en orden (público).</li>
 *   <li>POST   /api/guias                 : crea una guía (administrador).</li>
 *   <li>PUT    /api/guias/{id}            : actualiza título, descripción y categoría (administrador).</li>
 *   <li>DELETE /api/guias/{id}            : elimina la guía con sus pasos y avances (administrador).</li>
 * </ul>
 * Los pasos de cada guía se administran en {@link PasoApiController}.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@RestController
@RequestMapping("/api/guias")
public class GuiaApiController {

    private final GuiaService guiaService;

    /**
     * @param guiaService servicio de guías
     */
    public GuiaApiController(GuiaService guiaService) {
        this.guiaService = guiaService;
    }

    /**
     * Catálogo de guías.
     *
     * @param idCategoria filtro opcional por categoría
     * @return lista de guías en JSON
     */
    @GetMapping
    public List<GuiaResumenDto> listarGuias(
            @RequestParam(name = "categoria", required = false) Integer idCategoria) {
        return guiaService.listarResumenGuias(idCategoria);
    }

    /**
     * Guía completa con sus pasos. Si no existe responde 404 (ver ManejadorErroresApi).
     *
     * @param idGuia id de la guía
     * @return guía con pasos en JSON
     */
    @GetMapping("/{idGuia}")
    public GuiaDetalleDto obtenerGuia(@PathVariable("idGuia") Integer idGuia) {
        return guiaService.obtenerDetalleGuia(idGuia);
    }

    /**
     * Crea una guía sin pasos; los pasos se agregan con POST /api/guias/{id}/pasos.
     *
     * @param formulario título, descripción e idCategoria en JSON
     * @return 201 con la guía y el encabezado Location, 400 o 404 si la categoría no existe
     */
    @PostMapping
    @RequiereAdministrador
    public ResponseEntity<GuiaDetalleDto> crearGuia(@Valid @RequestBody GuiaFormulario formulario) {
        GuiaDetalleDto guia = guiaService.registrarGuiaParaApi(formulario);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{idGuia}").buildAndExpand(guia.idGuia()).toUri();
        return ResponseEntity.created(ubicacion).body(guia);
    }

    /**
     * @param idGuia     id de la guía
     * @param formulario datos nuevos en JSON
     * @return 200 con la guía actualizada y sus pasos, 400 o 404
     */
    @PutMapping("/{idGuia}")
    @RequiereAdministrador
    public GuiaDetalleDto actualizarGuia(@PathVariable("idGuia") Integer idGuia,
                                         @Valid @RequestBody GuiaFormulario formulario) {
        return guiaService.actualizarGuiaParaApi(idGuia, formulario);
    }

    /**
     * Elimina la guía. La base de datos borra en cascada sus pasos y el avance de las personas.
     *
     * @param idGuia id de la guía
     * @return 204 sin contenido o 404 si no existe
     */
    @DeleteMapping("/{idGuia}")
    @RequiereAdministrador
    public ResponseEntity<Void> eliminarGuia(@PathVariable("idGuia") Integer idGuia) {
        guiaService.eliminarGuia(idGuia);
        return ResponseEntity.noContent().build();
    }
}
