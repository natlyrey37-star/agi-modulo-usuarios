package co.edu.sena.agi.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.edu.sena.agi.dto.UsuarioFormulario;
import co.edu.sena.agi.excepcion.OperacionNoPermitidaException;
import co.edu.sena.agi.modelo.RolUsuario;
import co.edu.sena.agi.modelo.Usuario;
import co.edu.sena.agi.repositorio.UsuarioRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de las reglas de roles que agregó la versión 6.0 al servicio de usuarios.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@DisplayName("Reglas de roles en la administración de usuarios")
class UsuarioAdministracionServiceTest {

    private UsuarioRepository usuarioRepository;
    private UsuarioService usuarioService;

    @BeforeEach
    void prepararServicio() {
        usuarioRepository = mock(UsuarioRepository.class);
        usuarioService = new UsuarioService(usuarioRepository, new ContrasenaService());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    @Test
    @DisplayName("El registro público siempre crea la cuenta como usuario, aunque el JSON pida administrador")
    void registroPublicoIgnoraElRol() {
        UsuarioFormulario formulario = crearFormulario(RolUsuario.ADMINISTRADOR);

        Usuario usuario = usuarioService.registrarUsuario(formulario);

        assertEquals(RolUsuario.USUARIO, usuario.getRol());
    }

    @Test
    @DisplayName("La administración sí puede crear una cuenta con el rol administrador")
    void administracionEligeElRol() {
        Usuario usuario = usuarioService.registrarUsuarioAdministrado(crearFormulario(RolUsuario.ADMINISTRADOR));

        assertEquals(RolUsuario.ADMINISTRADOR, usuario.getRol());
    }

    @Test
    @DisplayName("Sin rol en el JSON, la administración crea la cuenta como usuario")
    void administracionSinRolCreaUsuario() {
        Usuario usuario = usuarioService.registrarUsuarioAdministrado(crearFormulario(null));

        assertEquals(RolUsuario.USUARIO, usuario.getRol());
    }

    @Test
    @DisplayName("Quien está conectado no puede quitarse su propio rol de administrador")
    void noSeQuitaSuPropioRol() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(crearUsuario(1, RolUsuario.ADMINISTRADOR)));

        OperacionNoPermitidaException error = assertThrows(OperacionNoPermitidaException.class,
                () -> usuarioService.actualizarUsuarioAdministrado(1, crearFormulario(RolUsuario.USUARIO), 1));

        assertEquals("No puede quitarse a sí mismo el rol de administrador.", error.getMessage());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("No se puede quitar el rol al último administrador")
    void noSeQuedaSinAdministradores() {
        when(usuarioRepository.findById(5)).thenReturn(Optional.of(crearUsuario(5, RolUsuario.ADMINISTRADOR)));
        when(usuarioRepository.countByRol(RolUsuario.ADMINISTRADOR)).thenReturn(1L);

        assertThrows(OperacionNoPermitidaException.class,
                () -> usuarioService.actualizarUsuarioAdministrado(5, crearFormulario(RolUsuario.USUARIO), 1));
    }

    @Test
    @DisplayName("Con dos administradores, uno le puede quitar el rol al otro")
    void quitaRolSiQuedanAdministradores() {
        when(usuarioRepository.findById(5)).thenReturn(Optional.of(crearUsuario(5, RolUsuario.ADMINISTRADOR)));
        when(usuarioRepository.countByRol(RolUsuario.ADMINISTRADOR)).thenReturn(2L);

        Usuario usuario = usuarioService.actualizarUsuarioAdministrado(5, crearFormulario(RolUsuario.USUARIO), 1);

        assertEquals(RolUsuario.USUARIO, usuario.getRol());
    }

    @Test
    @DisplayName("Si el JSON no trae rol, el rol actual se conserva")
    void sinRolSeConservaElActual() {
        when(usuarioRepository.findById(5)).thenReturn(Optional.of(crearUsuario(5, RolUsuario.ADMINISTRADOR)));

        Usuario usuario = usuarioService.actualizarUsuarioAdministrado(5, crearFormulario(null), 1);

        assertEquals(RolUsuario.ADMINISTRADOR, usuario.getRol());
    }

    @Test
    @DisplayName("El servicio web no deja eliminar la cuenta con la que se inició sesión")
    void noSeEliminaLaPropiaCuenta() {
        assertThrows(OperacionNoPermitidaException.class,
                () -> usuarioService.eliminarUsuarioAdministrado(1, 1));
        verify(usuarioRepository, never()).delete(any());
    }

    private UsuarioFormulario crearFormulario(String rol) {
        UsuarioFormulario formulario = new UsuarioFormulario();
        formulario.setNombres("Carmen");
        formulario.setApellidos("Ruiz Peña");
        formulario.setCedula("41234567");
        formulario.setCorreo("carmen.ruiz@correo.com");
        formulario.setContrasena("Carmen2026");
        formulario.setConfirmarContrasena("Carmen2026");
        formulario.setFechaNacimiento(LocalDate.of(1955, 3, 9));
        formulario.setRol(rol);
        return formulario;
    }

    private Usuario crearUsuario(int id, String rol) {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(id);
        usuario.setNombres("Cuenta");
        usuario.setApellidos("Prueba");
        usuario.setCedula("4123456" + id);
        usuario.setCorreo("cuenta" + id + "@correo.com");
        usuario.setContrasena("$2b$10$hashDePrueba");
        usuario.setFechaNacimiento(LocalDate.of(1955, 3, 9));
        usuario.setRol(rol);
        return usuario;
    }
}
