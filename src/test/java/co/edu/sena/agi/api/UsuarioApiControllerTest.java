package co.edu.sena.agi.api;

import static co.edu.sena.agi.api.SesionesPrueba.ADMINISTRADOR;
import static co.edu.sena.agi.api.SesionesPrueba.USUARIO;
import static co.edu.sena.agi.api.SesionesPrueba.conSesion;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.sena.agi.dto.ProgresoDto;
import co.edu.sena.agi.dto.ResumenProgresoDto;
import co.edu.sena.agi.dto.UsuarioFormulario;
import co.edu.sena.agi.excepcion.DatoDuplicadoException;
import co.edu.sena.agi.excepcion.OperacionNoPermitidaException;
import co.edu.sena.agi.excepcion.RecursoNoEncontradoException;
import co.edu.sena.agi.modelo.Usuario;
import co.edu.sena.agi.servicio.ProgresoService;
import co.edu.sena.agi.servicio.UsuarioService;
import co.edu.sena.agi.servicio.ValidadorUsuario;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas del servicio web de administración de usuarios.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@DisplayName("Servicio web de usuarios (administración)")
class UsuarioApiControllerTest {

    private static final String USUARIO_NUEVO = """
            {"nombres": "Carmen", "apellidos": "Ruiz Peña", "cedula": "41234567",
             "correo": "carmen.ruiz@correo.com", "fechaNacimiento": "1955-03-09",
             "contrasena": "Carmen2026", "confirmarContrasena": "Carmen2026", "rol": "usuario"}
            """;

    private UsuarioService usuarioService;
    private ProgresoService progresoService;
    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        usuarioService = mock(UsuarioService.class);
        progresoService = mock(ProgresoService.class);
        mockMvc = SesionesPrueba.crearMockMvc(
                new UsuarioApiController(usuarioService, new ValidadorUsuario(), progresoService));
    }

    @Test
    @DisplayName("Sin sesión responde 401 y no consulta la base de datos")
    void sinSesionResponde401() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Sin sesión"));
        verify(usuarioService, never()).listarUsuarios();
    }

    @Test
    @DisplayName("Una cuenta con el rol usuario recibe 403")
    void rolUsuarioResponde403() throws Exception {
        mockMvc.perform(conSesion(get("/api/usuarios"), USUARIO))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Acceso denegado"));
    }

    @Test
    @DisplayName("GET /api/usuarios lista las cuentas sin contraseñas")
    void listarUsuarios() throws Exception {
        when(usuarioService.listarUsuarios()).thenReturn(List.of(
                crearUsuario(1, "Administrador", "administrador"), crearUsuario(2, "Luis Alberto", "usuario")));

        mockMvc.perform(conSesion(get("/api/usuarios"), ADMINISTRADOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[1].nombres").value("Luis Alberto"))
                .andExpect(jsonPath("$[1].rol").value("usuario"))
                .andExpect(jsonPath("$[1].contrasena").doesNotExist());
    }

    @Test
    @DisplayName("GET /api/usuarios/99 responde 404 si no existe")
    void usuarioInexistenteResponde404() throws Exception {
        when(usuarioService.buscarUsuarioPorId(99))
                .thenThrow(new RecursoNoEncontradoException("No existe un usuario con el id 99."));

        mockMvc.perform(conSesion(get("/api/usuarios/99"), ADMINISTRADOR))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe un usuario con el id 99."));
    }

    @Test
    @DisplayName("POST /api/usuarios crea la cuenta y responde 201 con Location")
    void crearUsuarioResponde201() throws Exception {
        when(usuarioService.registrarUsuarioAdministrado(any(UsuarioFormulario.class)))
                .thenReturn(crearUsuario(5, "Carmen", "usuario"));

        mockMvc.perform(conSesion(post("/api/usuarios"), ADMINISTRADOR)
                        .contentType(MediaType.APPLICATION_JSON).content(USUARIO_NUEVO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/usuarios/5")))
                .andExpect(jsonPath("$.idUsuario").value(5));
    }

    @Test
    @DisplayName("POST /api/usuarios con datos inválidos responde 400 con el error de cada campo")
    void crearUsuarioInvalidoResponde400() throws Exception {
        String invalido = """
                {"nombres": "Carmen3", "apellidos": "", "cedula": "12", "correo": "sin-arroba",
                 "fechaNacimiento": "1955-03-09", "contrasena": "Carmen2026",
                 "confirmarContrasena": "Otra2026", "rol": "jefe"}
                """;
        mockMvc.perform(conSesion(post("/api/usuarios"), ADMINISTRADOR)
                        .contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombres").exists())
                .andExpect(jsonPath("$.errores.apellidos").exists())
                .andExpect(jsonPath("$.errores.cedula").exists())
                .andExpect(jsonPath("$.errores.correo").exists())
                .andExpect(jsonPath("$.errores.rol").value("El rol debe ser administrador o usuario."))
                .andExpect(jsonPath("$.errores.confirmarContrasena").value("Las contraseñas no coinciden."));
        verify(usuarioService, never()).registrarUsuarioAdministrado(any());
    }

    @Test
    @DisplayName("POST /api/usuarios con una cédula repetida responde 409")
    void crearUsuarioRepetidoResponde409() throws Exception {
        when(usuarioService.registrarUsuarioAdministrado(any(UsuarioFormulario.class)))
                .thenThrow(new DatoDuplicadoException("cedula", "Ya existe un usuario registrado con esa cédula."));

        mockMvc.perform(conSesion(post("/api/usuarios"), ADMINISTRADOR)
                        .contentType(MediaType.APPLICATION_JSON).content(USUARIO_NUEVO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errores.cedula").value("Ya existe un usuario registrado con esa cédula."));
    }

    @Test
    @DisplayName("PUT /api/usuarios/2 sin contraseña actualiza los datos y responde 200")
    void actualizarUsuarioSinContrasena() throws Exception {
        String cambios = """
                {"nombres": "Luis Alberto", "apellidos": "Moreno", "cedula": "19345678",
                 "correo": "luis.moreno@correo.com", "fechaNacimiento": "1952-08-23", "rol": "administrador"}
                """;
        when(usuarioService.actualizarUsuarioAdministrado(eq(2), any(UsuarioFormulario.class), eq(1)))
                .thenReturn(crearUsuario(2, "Luis Alberto", "administrador"));

        mockMvc.perform(conSesion(put("/api/usuarios/2"), ADMINISTRADOR)
                        .contentType(MediaType.APPLICATION_JSON).content(cambios))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("administrador"));
    }

    @Test
    @DisplayName("PUT que quita el propio rol de administrador responde 409")
    void quitarsePropioRolResponde409() throws Exception {
        String cambios = """
                {"nombres": "Administrador", "apellidos": "AGI", "cedula": "1000000001",
                 "correo": "admin@agi.com", "fechaNacimiento": "1990-01-01", "rol": "usuario"}
                """;
        when(usuarioService.actualizarUsuarioAdministrado(eq(1), any(UsuarioFormulario.class), eq(1)))
                .thenThrow(new OperacionNoPermitidaException("No puede quitarse a sí mismo el rol de administrador."));

        mockMvc.perform(conSesion(put("/api/usuarios/1"), ADMINISTRADOR)
                        .contentType(MediaType.APPLICATION_JSON).content(cambios))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Operación no permitida"));
    }

    @Test
    @DisplayName("DELETE /api/usuarios/2 responde 204")
    void eliminarUsuarioResponde204() throws Exception {
        doNothing().when(usuarioService).eliminarUsuarioAdministrado(2, 1);

        mockMvc.perform(conSesion(delete("/api/usuarios/2"), ADMINISTRADOR))
                .andExpect(status().isNoContent());
        verify(usuarioService).eliminarUsuarioAdministrado(2, 1);
    }

    @Test
    @DisplayName("DELETE de la propia cuenta responde 409")
    void eliminarPropiaCuentaResponde409() throws Exception {
        doThrow(new OperacionNoPermitidaException("No puede eliminar la cuenta con la que inició sesión."))
                .when(usuarioService).eliminarUsuarioAdministrado(1, 1);

        mockMvc.perform(conSesion(delete("/api/usuarios/1"), ADMINISTRADOR))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No puede eliminar la cuenta con la que inició sesión."));
    }

    @Test
    @DisplayName("GET /api/usuarios/2/progreso devuelve el resumen y el detalle del avance")
    void progresoDeUnUsuario() throws Exception {
        when(usuarioService.buscarUsuarioPorId(2)).thenReturn(crearUsuario(2, "Luis Alberto", "usuario"));
        when(progresoService.obtenerResumen(2)).thenReturn(ResumenProgresoDto.calcular(3, 1, 1));
        when(progresoService.listarProgreso(2)).thenReturn(List.of(
                new ProgresoDto(2, 2, "Tomar una foto", "multimedia", "en curso", LocalDate.of(2026, 12, 5)),
                new ProgresoDto(1, 1, "Hacer una llamada", "comunicación", "completada", LocalDate.of(2026, 12, 1))));

        mockMvc.perform(conSesion(get("/api/usuarios/2/progreso"), ADMINISTRADOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.nombres").value("Luis Alberto"))
                .andExpect(jsonPath("$.resumen.completadas").value(1))
                .andExpect(jsonPath("$.resumen.porcentajeAvance").value(33))
                .andExpect(jsonPath("$.guias", hasSize(2)))
                .andExpect(jsonPath("$.guias[1].estado").value("completada"));
    }

    private Usuario crearUsuario(int id, String nombres, String rol) {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(id);
        usuario.setNombres(nombres);
        usuario.setApellidos("Prueba");
        usuario.setCedula("1000000" + id);
        usuario.setCorreo("cuenta" + id + "@correo.com");
        usuario.setContrasena("$2b$10$hashDePrueba");
        usuario.setFechaNacimiento(LocalDate.of(1955, 3, 9));
        usuario.setRol(rol);
        return usuario;
    }
}
