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
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * Pruebas de la API REST de sesión que consume el front-end en React.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 4.0
 */
@DisplayName("API REST de sesión (front-end React)")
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
        mockMvc = MockMvcBuilders.standaloneSetup(new AutenticacionApiController(usuarioService))
                .setControllerAdvice(new ManejadorErroresApi())
                .build();
    }

    @Test
    @DisplayName("POST /ingresar con datos correctos crea la sesión y devuelve el nombre")
    void ingresarCorrectoCreaLaSesion() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(3);
        usuario.setNombres("María José");
        usuario.setCorreo("maria.gomez@correo.com");
        when(usuarioService.autenticarUsuario("maria.gomez@correo.com", "Clave2026")).thenReturn(Optional.of(usuario));

        mockMvc.perform(post("/api/autenticacion/ingresar").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\": \"maria.gomez@correo.com\", \"contrasena\": \"Clave2026\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombres").value("María José"))
                .andExpect(request().sessionAttribute(SesionInterceptor.ATRIBUTO_USUARIO_SESION, notNullValue()));
    }

    @Test
    @DisplayName("POST /ingresar con datos errados responde 401 con un mensaje que no revela cuál falló")
    void ingresarIncorrectoResponde401() throws Exception {
        when(usuarioService.autenticarUsuario("admin@agi.com", "ClaveErrada1")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/autenticacion/ingresar").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\": \"admin@agi.com\", \"contrasena\": \"ClaveErrada1\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("El correo o la contraseña no son correctos."));
    }

    @Test
    @DisplayName("POST /ingresar con campos vacíos responde 400 sin consultar la base de datos")
    void ingresarVacioResponde400() throws Exception {
        mockMvc.perform(post("/api/autenticacion/ingresar").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\": \"\", \"contrasena\": \"\"}"))
                .andExpect(status().isBadRequest());
        verify(usuarioService, never()).autenticarUsuario(any(), any());
    }

    @Test
    @DisplayName("POST /registro con datos válidos responde 201")
    void registroValidoResponde201() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(8);
        usuario.setNombres("Rosa Elena");
        usuario.setCorreo("rosa.pardo@correo.com");
        when(usuarioService.registrarUsuario(any(UsuarioFormulario.class))).thenReturn(usuario);

        mockMvc.perform(post("/api/autenticacion/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(REGISTRO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idUsuario").value(8));
    }

    @Test
    @DisplayName("POST /registro con contraseñas distintas y cédula con letras responde 400 por campo")
    void registroInvalidoDevuelveErroresPorCampo() throws Exception {
        String registroInvalido = REGISTRO_VALIDO
                .replace("\"52123456\"", "\"52A23\"")
                .replace("\"confirmarContrasena\": \"Rosa2026\"", "\"confirmarContrasena\": \"Otra2026\"");

        mockMvc.perform(post("/api/autenticacion/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registroInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.cedula").value(
                        "La cédula debe tener solo números, entre 6 y 15 dígitos."))
                .andExpect(jsonPath("$.errores.confirmarContrasena").value("Las contraseñas no coinciden."));
        verify(usuarioService, never()).registrarUsuario(any());
    }

    @Test
    @DisplayName("POST /registro con un correo ya registrado responde 400 en el campo correo")
    void registroDuplicadoResponde400() throws Exception {
        when(usuarioService.registrarUsuario(any(UsuarioFormulario.class)))
                .thenThrow(new DatoDuplicadoException("correo", "Ya existe un usuario registrado con ese correo."));

        mockMvc.perform(post("/api/autenticacion/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(REGISTRO_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.correo").value("Ya existe un usuario registrado con ese correo."));
    }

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
}
