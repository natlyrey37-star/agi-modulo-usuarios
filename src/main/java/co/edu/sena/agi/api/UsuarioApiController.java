package co.edu.sena.agi.api;

import co.edu.sena.agi.config.SesionInterceptor;
import co.edu.sena.agi.dto.ProgresoDto;
import co.edu.sena.agi.dto.ResumenProgresoDto;
import co.edu.sena.agi.dto.UsuarioDto;
import co.edu.sena.agi.dto.UsuarioFormulario;
import co.edu.sena.agi.dto.UsuarioSesion;
import co.edu.sena.agi.modelo.Usuario;
import co.edu.sena.agi.seguridad.RequiereAdministrador;
import co.edu.sena.agi.servicio.ProgresoService;
import co.edu.sena.agi.servicio.UsuarioService;
import co.edu.sena.agi.servicio.ValidadorUsuario;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Servicio web de administración de usuarios (CRUD de la tabla usuario).
 * Todo el controlador exige una cuenta con el rol administrador ({@link RequiereAdministrador}).
 * <ul>
 *   <li>GET    /api/usuarios                  : lista de usuarios.</li>
 *   <li>GET    /api/usuarios/{id}             : un usuario.</li>
 *   <li>POST   /api/usuarios                  : crea un usuario con el rol indicado.</li>
 *   <li>PUT    /api/usuarios/{id}             : actualiza los datos y el rol.</li>
 *   <li>DELETE /api/usuarios/{id}             : elimina el usuario y su avance.</li>
 *   <li>GET    /api/usuarios/{id}/progreso    : avance del usuario en las guías.</li>
 * </ul>
 * <p>
 * Reutiliza las mismas reglas que el formulario web: {@link ValidadorUsuario} para la
 * contraseña y la fecha, y {@link UsuarioService} para los datos únicos y el cifrado.
 * </p>
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@RestController
@RequestMapping("/api/usuarios")
@RequiereAdministrador
public class UsuarioApiController {

    private final UsuarioService usuarioService;
    private final ValidadorUsuario validadorUsuario;
    private final ProgresoService progresoService;

    /**
     * @param usuarioService   reglas de negocio de los usuarios
     * @param validadorUsuario reglas que dependen de varios campos
     * @param progresoService  avance de cada usuario en las guías
     */
    public UsuarioApiController(UsuarioService usuarioService, ValidadorUsuario validadorUsuario,
                                ProgresoService progresoService) {
        this.usuarioService = usuarioService;
        this.validadorUsuario = validadorUsuario;
        this.progresoService = progresoService;
    }

    /**
     * @return todos los usuarios ordenados por id, sin contraseñas
     */
    @GetMapping
    public List<UsuarioDto> listarUsuarios() {
        return usuarioService.listarUsuarios().stream()
                .map(UsuarioDto::desdeEntidad)
                .toList();
    }

    /**
     * @param idUsuario id del usuario
     * @return el usuario, o 404 si no existe
     */
    @GetMapping("/{idUsuario}")
    public UsuarioDto obtenerUsuario(@PathVariable("idUsuario") Integer idUsuario) {
        return UsuarioDto.desdeEntidad(usuarioService.buscarUsuarioPorId(idUsuario));
    }

    /**
     * Crea un usuario. A diferencia del registro público, aquí se puede elegir el rol.
     *
     * @param formulario datos de la cuenta en JSON
     * @param resultado  errores de validación de cada campo
     * @return 201 con el usuario y el encabezado Location, 400 si hay datos inválidos o 409 si
     *         la cédula o el correo ya existen
     */
    @PostMapping
    public ResponseEntity<Object> crearUsuario(@Valid @RequestBody UsuarioFormulario formulario,
                                               BindingResult resultado) {
        validadorUsuario.validar(formulario, resultado, true);
        if (resultado.hasErrors()) {
            return responderDatosInvalidos(resultado);
        }
        Usuario usuario = usuarioService.registrarUsuarioAdministrado(formulario);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{idUsuario}").buildAndExpand(usuario.getIdUsuario()).toUri();
        return ResponseEntity.created(ubicacion).body(UsuarioDto.desdeEntidad(usuario));
    }

    /**
     * Actualiza un usuario. Si la contraseña no se envía, se conserva la actual; si el rol no
     * se envía, también.
     *
     * @param idUsuario     id del usuario
     * @param formulario    datos nuevos en JSON
     * @param resultado     errores de validación
     * @param usuarioSesion administrador conectado
     * @return 200 con el usuario actualizado, 400, 404 o 409
     */
    @PutMapping("/{idUsuario}")
    public ResponseEntity<Object> actualizarUsuario(@PathVariable("idUsuario") Integer idUsuario,
                                                    @Valid @RequestBody UsuarioFormulario formulario,
                                                    BindingResult resultado,
                                                    @SessionAttribute(SesionInterceptor.ATRIBUTO_USUARIO_SESION)
                                                    UsuarioSesion usuarioSesion) {
        validadorUsuario.validar(formulario, resultado, false);
        if (resultado.hasErrors()) {
            return responderDatosInvalidos(resultado);
        }
        Usuario usuario = usuarioService.actualizarUsuarioAdministrado(idUsuario, formulario,
                usuarioSesion.getIdUsuario());
        return ResponseEntity.ok(UsuarioDto.desdeEntidad(usuario));
    }

    /**
     * Elimina un usuario. Su avance se borra en cascada (ON DELETE CASCADE).
     *
     * @param idUsuario     id del usuario
     * @param usuarioSesion administrador conectado (no puede eliminarse a sí mismo)
     * @return 204 sin contenido, 404 si no existe o 409 si es la propia cuenta
     */
    @DeleteMapping("/{idUsuario}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable("idUsuario") Integer idUsuario,
                                                @SessionAttribute(SesionInterceptor.ATRIBUTO_USUARIO_SESION)
                                                UsuarioSesion usuarioSesion) {
        usuarioService.eliminarUsuarioAdministrado(idUsuario, usuarioSesion.getIdUsuario());
        return ResponseEntity.noContent().build();
    }

    /**
     * Avance de un usuario: lo usa quien acompaña a la persona adulta mayor para saber qué ha
     * aprendido.
     *
     * @param idUsuario id del usuario
     * @return resumen y detalle del avance, o 404 si el usuario no existe
     */
    @GetMapping("/{idUsuario}/progreso")
    public Map<String, Object> obtenerProgresoUsuario(@PathVariable("idUsuario") Integer idUsuario) {
        Usuario usuario = usuarioService.buscarUsuarioPorId(idUsuario);
        ResumenProgresoDto resumen = progresoService.obtenerResumen(idUsuario);
        List<ProgresoDto> guias = progresoService.listarProgreso(idUsuario);

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("usuario", UsuarioDto.desdeEntidad(usuario));
        respuesta.put("resumen", resumen);
        respuesta.put("guias", guias);
        return respuesta;
    }

    /** Responde 400 con un mensaje por campo (mismo formato que ManejadorErroresApi). */
    private ResponseEntity<Object> responderDatosInvalidos(BindingResult resultado) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : resultado.getFieldErrors()) {
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Revise los datos marcados.");
        detalle.setTitle("Datos inválidos");
        detalle.setProperty("errores", errores);
        return ResponseEntity.badRequest().body(detalle);
    }
}
