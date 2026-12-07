package co.edu.sena.agi.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import co.edu.sena.agi.dto.UsuarioFormulario;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

/**
 * Pruebas de las reglas que comparten el formulario web y el servicio web de registro.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 5.0
 */
@DisplayName("Reglas compartidas de registro y edición de usuarios")
class ValidadorUsuarioTest {

    private final ValidadorUsuario validador = new ValidadorUsuario();

    /** Valida un usuario nacido en 1958 con la contraseña y la confirmación indicadas. */
    private Errors validar(String contrasena, String confirmacion, boolean esRegistro) {
        UsuarioFormulario formulario = new UsuarioFormulario();
        formulario.setFechaNacimiento(LocalDate.of(1958, 4, 12));
        formulario.setContrasena(contrasena);
        formulario.setConfirmarContrasena(confirmacion);
        Errors errores = new BeanPropertyBindingResult(formulario, "usuarioFormulario");
        validador.validar(formulario, errores, esRegistro);
        return errores;
    }

    private String codigoError(Errors errores, String campo) {
        return errores.getFieldError(campo).getCode();
    }

    @Test
    @DisplayName("Acepta una contraseña que coincide con su confirmación")
    void aceptaContrasenaCorrecta() {
        assertFalse(validar("Rosa2026", "Rosa2026", true).hasErrors());
    }

    @Test
    @DisplayName("Al registrarse, la contraseña es obligatoria")
    void exigeContrasenaAlRegistrarse() {
        assertEquals("requerida", codigoError(validar("", "", true), "contrasena"));
        assertEquals("requerida", codigoError(validar(null, null, true), "contrasena"));
    }

    @Test
    @DisplayName("Al editar, la contraseña vacía se acepta porque conserva la actual")
    void permiteContrasenaVaciaAlEditar() {
        assertFalse(validar("", "", false).hasErrors());
    }

    @Test
    @DisplayName("Rechaza una contraseña de solo espacios")
    void rechazaContrasenaDeSoloEspacios() {
        assertEquals("enBlanco", codigoError(validar("        ", "        ", true), "contrasena"));
    }

    @Test
    @DisplayName("Rechaza una contraseña de 50 letras con tilde, que supera los 72 bytes de BCrypt")
    void rechazaContrasenaQueSuperaElLimiteDeBcrypt() {
        String contrasena = "ñ".repeat(50);
        assertEquals("muyLarga", codigoError(validar(contrasena, contrasena, true), "contrasena"));
    }

    @Test
    @DisplayName("Rechaza la confirmación diferente o ausente")
    void rechazaConfirmacionDiferente() {
        assertEquals("diferente", codigoError(validar("Rosa2026", "rosa2026", true), "confirmarContrasena"));
        assertEquals("diferente", codigoError(validar("Rosa2026", null, true), "confirmarContrasena"));
    }

    @Test
    @DisplayName("Acepta nacimientos desde el 1 de enero de 1900 y rechaza los anteriores")
    void validaLaFechaMinima() {
        UsuarioFormulario formulario = new UsuarioFormulario();
        formulario.setFechaNacimiento(LocalDate.of(1900, 1, 1));
        Errors errores = new BeanPropertyBindingResult(formulario, "usuarioFormulario");
        validador.validar(formulario, errores, false);
        assertFalse(errores.hasErrors());

        formulario.setFechaNacimiento(LocalDate.of(1899, 12, 31));
        validador.validar(formulario, errores, false);
        assertEquals("minima", codigoError(errores, "fechaNacimiento"));
    }
}
