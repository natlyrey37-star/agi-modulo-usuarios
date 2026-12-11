package co.edu.sena.agi.api;

import co.edu.sena.agi.config.SesionInterceptor;
import co.edu.sena.agi.dto.ProgresoDto;
import co.edu.sena.agi.dto.ProgresoFormulario;
import co.edu.sena.agi.dto.ResumenProgresoDto;
import co.edu.sena.agi.dto.UsuarioSesion;
import co.edu.sena.agi.seguridad.RequiereSesion;
import co.edu.sena.agi.servicio.ProgresoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * Servicio web del avance de la persona conectada en las guías (tabla progreso).
 * Todo el controlador exige sesión ({@link RequiereSesion}); cada persona solo ve y cambia
 * su propio avance, porque el id del usuario sale de la sesión y no de la URL.
 * <ul>
 *   <li>GET    /api/progreso                 : avance en cada guía abierta.</li>
 *   <li>GET    /api/progreso/resumen         : guías completadas, en curso y sin empezar.</li>
 *   <li>GET    /api/progreso/guias/{idGuia}  : avance en una guía.</li>
 *   <li>PUT    /api/progreso/guias/{idGuia}  : guarda el estado (en curso, completada...).</li>
 *   <li>DELETE /api/progreso/guias/{idGuia}  : borra el avance para empezar de nuevo.</li>
 * </ul>
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@RestController
@RequestMapping("/api/progreso")
@RequiereSesion
public class ProgresoApiController {

    private final ProgresoService progresoService;

    /**
     * @param progresoService reglas del avance
     */
    public ProgresoApiController(ProgresoService progresoService) {
        this.progresoService = progresoService;
    }

    /**
     * @param usuarioSesion persona conectada
     * @return avance en cada guía, del más reciente al más antiguo
     */
    @GetMapping
    public List<ProgresoDto> listarProgreso(
            @SessionAttribute(SesionInterceptor.ATRIBUTO_USUARIO_SESION) UsuarioSesion usuarioSesion) {
        return progresoService.listarProgreso(usuarioSesion.getIdUsuario());
    }

    /**
     * @param usuarioSesion persona conectada
     * @return conteos y porcentaje de avance sobre todo el catálogo
     */
    @GetMapping("/resumen")
    public ResumenProgresoDto obtenerResumen(
            @SessionAttribute(SesionInterceptor.ATRIBUTO_USUARIO_SESION) UsuarioSesion usuarioSesion) {
        return progresoService.obtenerResumen(usuarioSesion.getIdUsuario());
    }

    /**
     * @param idGuia        id de la guía
     * @param usuarioSesion persona conectada
     * @return avance en la guía, o 404 si todavía no la abre
     */
    @GetMapping("/guias/{idGuia}")
    public ProgresoDto obtenerProgreso(@PathVariable("idGuia") Integer idGuia,
                                       @SessionAttribute(SesionInterceptor.ATRIBUTO_USUARIO_SESION)
                                       UsuarioSesion usuarioSesion) {
        return progresoService.obtenerProgreso(usuarioSesion.getIdUsuario(), idGuia);
    }

    /**
     * Guarda el estado de la guía. PUT porque repetir la misma petición deja el mismo
     * resultado (es idempotente): crea el registro la primera vez y luego lo actualiza.
     *
     * @param idGuia        id de la guía
     * @param formulario    estado en JSON
     * @param usuarioSesion persona conectada
     * @return 200 con el avance guardado, 400 si el estado no es válido o 404 si la guía no existe
     */
    @PutMapping("/guias/{idGuia}")
    public ProgresoDto registrarAvance(@PathVariable("idGuia") Integer idGuia,
                                       @Valid @RequestBody ProgresoFormulario formulario,
                                       @SessionAttribute(SesionInterceptor.ATRIBUTO_USUARIO_SESION)
                                       UsuarioSesion usuarioSesion) {
        return progresoService.registrarAvance(usuarioSesion.getIdUsuario(), idGuia, formulario.estado());
    }

    /**
     * @param idGuia        id de la guía
     * @param usuarioSesion persona conectada
     * @return 204 sin contenido, o 404 si no había avance
     */
    @DeleteMapping("/guias/{idGuia}")
    public ResponseEntity<Void> reiniciarProgreso(@PathVariable("idGuia") Integer idGuia,
                                                  @SessionAttribute(SesionInterceptor.ATRIBUTO_USUARIO_SESION)
                                                  UsuarioSesion usuarioSesion) {
        progresoService.reiniciarProgreso(usuarioSesion.getIdUsuario(), idGuia);
        return ResponseEntity.noContent().build();
    }
}
