package co.edu.sena.agi.api;

import co.edu.sena.agi.config.SesionInterceptor;
import co.edu.sena.agi.dto.CredencialesDto;
import co.edu.sena.agi.dto.UsuarioFormulario;
import co.edu.sena.agi.dto.UsuarioSesion;
import co.edu.sena.agi.excepcion.DatoDuplicadoException;
import co.edu.sena.agi.modelo.Usuario;
import co.edu.sena.agi.servicio.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST de sesión que usa el front-end en React (versión 4.0).
 * <ul>
 *   <li>POST /api/autenticacion/ingresar : valida correo y contraseña y crea la sesión.</li>
 *   <li>POST /api/autenticacion/registro : crea una cuenta nueva.</li>
 *   <li>GET  /api/autenticacion/sesion   : devuelve el usuario conectado (o 401).</li>
 *   <li>POST /api/autenticacion/salir    : cierra la sesión.</li>
 * </ul>
 * <p>
 * Reutiliza las mismas reglas de {@link UsuarioService} y el mismo atributo de sesión
 * que la aplicación web con Thymeleaf, para que ambas compartan el inicio de sesión.
 * Los errores se responden con el formato ProblemDetail (RFC 9457), igual que el resto de la API.
 * </p>
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 4.0
 */
@RestController
@RequestMapping("/api/autenticacion")
public class AutenticacionApiController {

    /** Fecha mínima aceptada en el registro (la misma regla del formulario web). */
    private static final LocalDate FECHA_MINIMA_NACIMIENTO = LocalDate.of(1900, 1, 1);

    private final UsuarioService usuarioService;

    /**
     * @param usuarioService reglas de negocio de los usuarios
     */
    public AutenticacionApiController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * Inicia sesión con correo y contraseña.
     *
     * @param credenciales correo y contraseña en JSON
     * @param request      petición, para crear la sesión
     * @return 200 con los datos del usuario, 400 si faltan datos o 401 si no coinciden
     */
    @PostMapping("/ingresar")
    public ResponseEntity<Object> ingresar(@RequestBody(required = false) CredencialesDto credenciales,
                                           HttpServletRequest request) {
        if (credenciales == null || !StringUtils.hasText(credenciales.correo())
                || !StringUtils.hasText(credenciales.contrasena())) {
            return responderError(HttpStatus.BAD_REQUEST, "Datos incompletos", "Escriba su correo y su contraseña.");
        }

        Optional<Usuario> usuarioAutenticado =
                usuarioService.autenticarUsuario(credenciales.correo(), credenciales.contrasena());
        if (usuarioAutenticado.isEmpty()) {
            // Mismo mensaje para correo o contraseña errados: no se revela cuál de los dos falló
            return responderError(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas",
                    "El correo o la contraseña no son correctos.");
        }

        // Se cambia el id de la sesión al autenticar para evitar la fijación de sesión
        HttpSession sesion = request.getSession();
        request.changeSessionId();
        UsuarioSesion usuarioSesion = UsuarioSesion.desdeUsuario(usuarioAutenticado.get());
        sesion.setAttribute(SesionInterceptor.ATRIBUTO_USUARIO_SESION, usuarioSesion);
        return ResponseEntity.ok(usuarioSesion);
    }

    /**
     * Registra una cuenta nueva desde el front-end.
     *
     * @param formulario datos del registro en JSON (validados con Bean Validation)
     * @param resultado  errores de validación de cada campo
     * @return 201 con los datos básicos del usuario, o 400 con los errores por campo
     */
    @PostMapping("/registro")
    public ResponseEntity<Object> registrar(@Valid @RequestBody UsuarioFormulario formulario,
                                            BindingResult resultado) {
        validarReglasAdicionales(formulario, resultado);
        if (!resultado.hasErrors()) {
            try {
                Usuario usuario = usuarioService.registrarUsuario(formulario);
                return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioSesion.desdeUsuario(usuario));
            } catch (DatoDuplicadoException excepcion) {
                resultado.rejectValue(excepcion.getCampo(), "duplicado", excepcion.getMessage());
            }
        }

        // Se devuelve un mensaje por campo para mostrarlo debajo de cada caja de texto
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : resultado.getFieldErrors()) {
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Revise los datos marcados en el formulario.");
        detalle.setTitle("Datos inválidos");
        detalle.setProperty("errores", errores);
        return ResponseEntity.badRequest().body(detalle);
    }

    /**
     * Informa si hay una sesión iniciada; el front-end lo consulta al abrir o recargar la página.
     *
     * @param request petición actual
     * @return 200 con el usuario conectado, o 401 si no hay sesión
     */
    @GetMapping("/sesion")
    public ResponseEntity<Object> consultarSesion(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        Object usuarioSesion = sesion == null ? null : sesion.getAttribute(SesionInterceptor.ATRIBUTO_USUARIO_SESION);
        if (usuarioSesion == null) {
            return responderError(HttpStatus.UNAUTHORIZED, "Sin sesión", "No hay una sesión iniciada.");
        }
        return ResponseEntity.ok(usuarioSesion);
    }

    /**
     * Cierra la sesión (POST, porque cambia el estado del servidor).
     *
     * @param request petición actual
     * @return 204 sin contenido
     */
    @PostMapping("/salir")
    public ResponseEntity<Void> salir(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        return ResponseEntity.noContent().build();
    }

    /** Reglas que dependen de varios campos: contraseña obligatoria, confirmación y fecha mínima. */
    private void validarReglasAdicionales(UsuarioFormulario formulario, BindingResult resultado) {
        if (!formulario.tieneContrasena()) {
            resultado.rejectValue("contrasena", "requerida", "Escriba una contraseña.");
        } else if (!formulario.getContrasena().equals(formulario.getConfirmarContrasena())) {
            resultado.rejectValue("confirmarContrasena", "diferente", "Las contraseñas no coinciden.");
        }
        LocalDate fechaNacimiento = formulario.getFechaNacimiento();
        if (fechaNacimiento != null && fechaNacimiento.isBefore(FECHA_MINIMA_NACIMIENTO)) {
            resultado.rejectValue("fechaNacimiento", "minima", "La fecha de nacimiento no puede ser anterior a 1900.");
        }
    }

    /** Arma una respuesta de error con el formato ProblemDetail. */
    private ResponseEntity<Object> responderError(HttpStatus estado, String titulo, String mensaje) {
        ProblemDetail detalle = ProblemDetail.forStatusAndDetail(estado, mensaje);
        detalle.setTitle(titulo);
        return ResponseEntity.status(estado).body(detalle);
    }
}
