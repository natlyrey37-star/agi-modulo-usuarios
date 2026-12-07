package co.edu.sena.agi.api;

import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.sena.agi.config.SesionInterceptor;
import co.edu.sena.agi.dto.UsuarioFormulario;
import co.edu.sena.agi.dto.UsuarioSesion;
import co.edu.sena.agi.excepcion.DatoDuplicadoException;
import co.edu.sena.agi.modelo.Usuario;
import co.edu.sena.agi.servicio.UsuarioService;
import co.edu.sena.agi.servicio.ValidadorUsuario;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * Pruebas del servicio web de registro e inicio de sesión (caso de la evidencia AA5-EV01).
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 5.0
 */
@DisplayName("Servicio web de registro e inicio de sesión")
class AutenticacionApiControllerTest {

    /** Registro válido: cumple todas las reglas de HU-02. */
    private static final String REGISTRO_VALIDO = """
            {"nombres": "Rosa Elena", "apellidos": "Pardo", "cedula": "52123456",
             "correo": "rosa.pardo@correo.com", "fechaNacimiento": "1958-04-12",
             "contrasena": "Rosa2026", "confirmarContrasena": "Rosa2026"}
            """;

    private UsuarioService usuarioService;
    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        usuarioService = mock(UsuarioService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new AutenticacionApiController(usuarioService,
                        new ValidadorUsuario()))
                .setControllerAdvice(new ManejadorErroresApi())
                .build();
    }

    // =================================================================
    // Inicio de sesión
    // =================================================================

    @Test
    @DisplayName("POST /ingresar con datos correctos responde «Autenticación satisfactoria» y crea la sesión")
    void ingresarCorrectoCreaLaSesion() throws Exception {
        Usuario usuario = crearUsuario(3, "María José", "maria.gomez@correo.com");
        when(usuarioService.autenticarUsuario("maria.gomez@correo.com", "Clave2026")).thenReturn(Optional.of(usuario));

        mockMvc.perform(ingresar("{\"usuario\": \"maria.gomez@correo.com\", \"contrasena\": \"Clave2026\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Autenticación satisfactoria."))
                .andExpect(jsonPath("$.usuario.nombres").value("María José"))
                .andExpect(jsonPath("$.usuario.contrasena").doesNotExist())
                .andExpect(request().sessionAttribute(SesionInterceptor.ATRIBUTO_USUARIO_SESION, notNullValue()));
    }

    @Test
    @DisplayName("POST /ingresar también acepta el nombre «correo» que usaba la versión 4.0")
    void ingresarAceptaElNombreCorreo() throws Exception {
        Usuario usuario = crearUsuario(3, "María José", "maria.gomez@correo.com");
        when(usuarioService.autenticarUsuario("maria.gomez@correo.com", "Clave2026")).thenReturn(Optional.of(usuario));

        mockMvc.perform(ingresar("{\"correo\": \"maria.gomez@correo.com\", \"contrasena\": \"Clave2026\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /ingresar con datos errados responde 401 «Error en la autenticación» y no crea la sesión")
    void ingresarIncorrectoResponde401() throws Exception {
        when(usuarioService.autenticarUsuario("admin@agi.com", "ClaveErrada1")).thenReturn(Optional.empty());

        mockMvc.perform(ingresar("{\"usuario\": \"admin@agi.com\", \"contrasena\": \"ClaveErrada1\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Error en la autenticación"))
                .andExpect(jsonPath("$.detail").value(
                        "Error en la autenticación: el usuario o la contraseña no son correctos."))
                .andExpect(request().sessionAttributeDoesNotExist(SesionInterceptor.ATRIBUTO_USUARIO_SESION));
    }

    @Test
    @DisplayName("POST /ingresar con campos vacíos responde 400 sin consultar la base de datos")
    void ingresarVacioResponde400() throws Exception {
        mockMvc.perform(ingresar("{\"usuario\": \"\", \"contrasena\": \"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.usuario").value("Escriba el usuario."))
                .andExpect(jsonPath("$.errores.contrasena").value("Escriba la contraseña."));
        verify(usuarioService, never()).autenticarUsuario(any(), any());
    }

    @ParameterizedTest(name = "cuerpo: [{0}]")
    @ValueSource(strings = {"", "null", "{\"usuario\": \"admin@agi.com\"", "usuario=admin"})
    @DisplayName("POST /ingresar con un JSON vacío o mal escrito responde 400")
    void ingresarConJsonInvalidoResponde400(String cuerpo) throws Exception {
        mockMvc.perform(ingresar(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("JSON inválido"));
    }

    // =================================================================
    // Registro
    // =================================================================

    @Test
    @DisplayName("POST /registro con datos válidos responde 201 con el mensaje y el usuario, sin la contraseña")
    void registroValidoResponde201() throws Exception {
        Usuario usuario = crearUsuario(8, "Rosa Elena", "rosa.pardo@correo.com");
        when(usuarioService.registrarUsuario(any(UsuarioFormulario.class))).thenReturn(usuario);

        mockMvc.perform(registrar(REGISTRO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensaje").value("Registro satisfactorio. Ya puede iniciar sesión."))
                .andExpect(jsonPath("$.usuario.idUsuario").value(8))
                .andExpect(jsonPath("$.usuario.contrasena").doesNotExist());
    }

    @Test
    @DisplayName("POST /registro con contraseñas distintas y cédula con letras responde 400 por campo")
    void registroInvalidoDevuelveErroresPorCampo() throws Exception {
        String registroInvalido = REGISTRO_VALIDO
                .replace("\"52123456\"", "\"52A23\"")
                .replace("\"confirmarContrasena\": \"Rosa2026\"", "\"confirmarContrasena\": \"Otra2026\"");

        mockMvc.perform(registrar(registroInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.cedula").value(
                        "La cédula debe tener solo números, entre 6 y 15 dígitos."))
                .andExpect(jsonPath("$.errores.confirmarContrasena").value("Las contraseñas no coinciden."));
        verify(usuarioService, never()).registrarUsuario(any());
    }

    @Test
    @DisplayName("POST /registro con un objeto vacío marca todos los campos obligatorios")
    void registroVacioMarcaTodosLosCampos() throws Exception {
        mockMvc.perform(registrar("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombres").exists())
                .andExpect(jsonPath("$.errores.apellidos").exists())
                .andExpect(jsonPath("$.errores.cedula").exists())
                .andExpect(jsonPath("$.errores.correo").exists())
                .andExpect(jsonPath("$.errores.fechaNacimiento").exists())
                .andExpect(jsonPath("$.errores.contrasena").value("Escriba una contraseña."));
    }

    @Test
    @DisplayName("POST /registro con una fecha que no existe responde 400")
    void registroConFechaInexistenteResponde400() throws Exception {
        mockMvc.perform(registrar(REGISTRO_VALIDO.replace("1958-04-12", "1958-02-31")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("JSON inválido"));
        verify(usuarioService, never()).registrarUsuario(any());
    }

    @Test
    @DisplayName("POST /registro con un correo ya registrado responde 409 en el campo correo")
    void registroDuplicadoResponde409() throws Exception {
        when(usuarioService.registrarUsuario(any(UsuarioFormulario.class)))
                .thenThrow(new DatoDuplicadoException("correo", "Ya existe un usuario registrado con ese correo."));

        mockMvc.perform(registrar(REGISTRO_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errores.correo").value("Ya existe un usuario registrado con ese correo."));
    }

    @Test
    @DisplayName("POST /registro responde 409 si la base de datos rechaza un registro simultáneo")
    void registroSimultaneoResponde409() throws Exception {
        when(usuarioService.registrarUsuario(any(UsuarioFormulario.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate entry"));

        mockMvc.perform(registrar(REGISTRO_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("La cédula o el correo ya están registrados."));
    }

    // =================================================================
    // Consulta y cierre de la sesión
    // =================================================================

    @Test
    @DisplayName("GET /sesion sin sesión responde 401 y con sesión devuelve el usuario")
    void consultarSesion() throws Exception {
        mockMvc.perform(get("/api/autenticacion/sesion"))
                .andExpect(status().isUnauthorized());

        UsuarioSesion usuarioSesion = new UsuarioSesion(3, "María José", "maria.gomez@correo.com");
        mockMvc.perform(get("/api/autenticacion/sesion")
                        .sessionAttr(SesionInterceptor.ATRIBUTO_USUARIO_SESION, usuarioSesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombres").value("María José"));
    }

    @Test
    @DisplayName("POST /salir cierra la sesión y responde 204")
    void salirCierraLaSesion() throws Exception {
        UsuarioSesion usuarioSesion = new UsuarioSesion(3, "María José", "maria.gomez@correo.com");
        mockMvc.perform(post("/api/autenticacion/salir")
                        .sessionAttr(SesionInterceptor.ATRIBUTO_USUARIO_SESION, usuarioSesion))
                .andExpect(status().isNoContent());
    }

    /** Petición POST al servicio de inicio de sesión con el JSON indicado. */
    private MockHttpServletRequestBuilder ingresar(String json) {
        return post("/api/autenticacion/ingresar").contentType(MediaType.APPLICATION_JSON).content(json);
    }

    /** Petición POST al servicio de registro con el JSON indicado. */
    private MockHttpServletRequestBuilder registrar(String json) {
        return post("/api/autenticacion/registro").contentType(MediaType.APPLICATION_JSON).content(json);
    }

    /** Usuario como el que devolvería la base de datos. */
    private Usuario crearUsuario(int idUsuario, String nombres, String correo) {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(idUsuario);
        usuario.setNombres(nombres);
        usuario.setCorreo(correo);
        return usuario;
    }
}
