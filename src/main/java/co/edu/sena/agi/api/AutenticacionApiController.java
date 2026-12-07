package co.edu.sena.agi.api;

import co.edu.sena.agi.config.SesionInterceptor;
import co.edu.sena.agi.dto.CredencialesDto;
import co.edu.sena.agi.dto.RespuestaAutenticacion;
import co.edu.sena.agi.dto.UsuarioFormulario;
import co.edu.sena.agi.dto.UsuarioSesion;
import co.edu.sena.agi.modelo.Usuario;
import co.edu.sena.agi.servicio.UsuarioService;
import co.edu.sena.agi.servicio.ValidadorUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Servicio web (API REST) de registro e inicio de sesión.
 * <ul>
 *   <li>POST /api/autenticacion/registro : crea una cuenta nueva.</li>
 *   <li>POST /api/autenticacion/ingresar : recibe un usuario y una contraseña y responde si la
 *       autenticación fue satisfactoria o si hubo un error.</li>
 *   <li>GET  /api/autenticacion/sesion   : devuelve el usuario conectado (o 401).</li>
 *   <li>POST /api/autenticacion/salir    : cierra la sesión.</li>
 * </ul>
 * <p>
 * El controlador solo recibe la petición, pide validar los datos y arma la respuesta. Las reglas
 * están en {@link ValidadorUsuario} y {@link UsuarioService}, que también usa la aplicación web.
 * Los errores se responden con el formato ProblemDetail (RFC 9457); los que son comunes a toda
 * la API (datos repetidos, JSON mal escrito) los arma {@link ManejadorErroresApi}.
 * </p>
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 5.0
 */
@RestController
@RequestMapping("/api/autenticacion")
public class AutenticacionApiController {

    private static final String MENSAJE_AUTENTICACION_CORRECTA = "Autenticación satisfactoria.";
    private static final String MENSAJE_REGISTRO_CORRECTO = "Registro satisfactorio. Ya puede iniciar sesión.";
    private static final String TITULO_ERROR_AUTENTICACION = "Error en la autenticación";

    private final UsuarioService usuarioService;
    private final ValidadorUsuario validadorUsuario;

    /**
     * Spring entrega las dependencias por el constructor (inyección de dependencias).
     *
     * @param usuarioService   reglas de negocio de los usuarios
     * @param validadorUsuario reglas de validación que dependen de varios campos
     */
    public AutenticacionApiController(UsuarioService usuarioService, ValidadorUsuario validadorUsuario) {
        this.usuarioService = usuarioService;
        this.validadorUsuario = validadorUsuario;
    }

    /**
     * Servicio de registro: crea una cuenta con la contraseña cifrada.
     * {@code @Valid} revisa las anotaciones del formulario antes de entrar al método.
     *
     * @param formulario datos de la cuenta en JSON
     * @param resultado  errores de validación de cada campo
     * @return 201 con el mensaje y el usuario creado, 400 si hay datos inválidos o 409 si la
     *         cédula o el correo ya están registrados
     */
    @PostMapping("/registro")
    public ResponseEntity<Object> registrar(@Valid @RequestBody UsuarioFormulario formulario,
                                            BindingResult resultado) {
        validadorUsuario.validar(formulario, resultado, true);
        if (resultado.hasErrors()) {
            return responderDatosInvalidos(resultado);
        }

        // Si la cédula o el correo ya existen, el servicio lanza DatoDuplicadoException
        // y ManejadorErroresApi responde 409
        Usuario usuario = usuarioService.registrarUsuario(formulario);
        RespuestaAutenticacion respuesta =
                new RespuestaAutenticacion(MENSAJE_REGISTRO_CORRECTO, UsuarioSesion.desdeUsuario(usuario));
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    /**
     * Servicio de inicio de sesión: recibe un usuario y una contraseña.
     *
     * @param credenciales usuario y contraseña en JSON
     * @param resultado    errores de validación (campos vacíos o demasiado largos)
     * @param request      petición, para crear la sesión
     * @return 200 con "Autenticación satisfactoria", 400 si faltan datos o 401 con
     *         "Error en la autenticación" si no coinciden
     */
    @PostMapping("/ingresar")
    public ResponseEntity<Object> ingresar(@Valid @RequestBody CredencialesDto credenciales,
                                           BindingResult resultado, HttpServletRequest request) {
        if (resultado.hasErrors()) {
            return responderDatosInvalidos(resultado);
        }

        Optional<Usuario> usuarioAutenticado =
                usuarioService.autenticarUsuario(credenciales.usuario(), credenciales.contrasena());
        if (usuarioAutenticado.isEmpty()) {
            // Mismo mensaje para usuario o contraseña errados: no se revela cuál de los dos falló
            return responderError(HttpStatus.UNAUTHORIZED, TITULO_ERROR_AUTENTICACION,
                    "Error en la autenticación: el usuario o la contraseña no son correctos.");
        }

        UsuarioSesion usuarioSesion = UsuarioSesion.desdeUsuario(usuarioAutenticado.get());
        // Se cambia el id de la sesión al autenticar para evitar la fijación de sesión
        HttpSession sesion = request.getSession();
        request.changeSessionId();
        sesion.setAttribute(SesionInterceptor.ATRIBUTO_USUARIO_SESION, usuarioSesion);
        return ResponseEntity.ok(new RespuestaAutenticacion(MENSAJE_AUTENTICACION_CORRECTA, usuarioSesion));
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

    /** Responde 400 con un mensaje por campo, para mostrarlo debajo de cada caja de texto. */
    private ResponseEntity<Object> responderDatosInvalidos(BindingResult resultado) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : resultado.getFieldErrors()) {
            // Si un campo tiene varios errores se deja solo el primero
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Revise los datos marcados en el formulario.");
        detalle.setTitle("Datos inválidos");
        detalle.setProperty("errores", errores);
        return ResponseEntity.badRequest().body(detalle);
    }

    /** Arma una respuesta de error con el formato ProblemDetail. */
    private ResponseEntity<Object> responderError(HttpStatus estado, String titulo, String mensaje) {
        ProblemDetail detalle = ProblemDetail.forStatusAndDetail(estado, mensaje);
        detalle.setTitle(titulo);
        return ResponseEntity.status(estado).body(detalle);
    }
}
