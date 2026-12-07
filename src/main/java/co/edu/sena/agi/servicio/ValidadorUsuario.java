package co.edu.sena.agi.servicio;

import co.edu.sena.agi.dto.UsuarioFormulario;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.validation.Errors;

/**
 * Reglas del usuario que no se pueden expresar con una sola anotación de Bean Validation,
 * porque dependen de varios campos o de si se está registrando o editando.
 * <p>
 * Es un componente reutilizable: lo usan el formulario web y el servicio web de registro,
 * de modo que las dos entradas a la aplicación exigen exactamente lo mismo.
 * </p>
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 5.0
 */
@Component
public class ValidadorUsuario {

    /** Fecha de nacimiento más antigua que se acepta. */
    private static final LocalDate FECHA_MINIMA_NACIMIENTO = LocalDate.of(1900, 1, 1);

    /** BCrypt no admite contraseñas de más de 72 bytes (una letra con tilde ocupa 2). */
    private static final int MAXIMO_BYTES_BCRYPT = 72;

    /**
     * Revisa los datos y agrega los errores encontrados al resultado de la validación.
     *
     * @param formulario datos escritos por la persona
     * @param errores    resultado donde se acumulan los mensajes de cada campo
     * @param esRegistro true al crear la cuenta (contraseña obligatoria); false al editarla
     */
    public void validar(UsuarioFormulario formulario, Errors errores, boolean esRegistro) {
        validarContrasena(formulario, errores, esRegistro);

        LocalDate fechaNacimiento = formulario.getFechaNacimiento();
        if (fechaNacimiento != null && fechaNacimiento.isBefore(FECHA_MINIMA_NACIMIENTO)) {
            errores.rejectValue("fechaNacimiento", "minima",
                    "La fecha de nacimiento no puede ser anterior a 1900.");
        }
    }

    /** La contraseña debe existir al registrarse, no ser solo espacios y coincidir con la confirmación. */
    private void validarContrasena(UsuarioFormulario formulario, Errors errores, boolean esRegistro) {
        if (!formulario.tieneContrasena()) {
            // Al editar, la contraseña vacía significa "conservar la actual"
            if (esRegistro) {
                errores.rejectValue("contrasena", "requerida", "Escriba una contraseña.");
            }
            return;
        }

        String contrasena = formulario.getContrasena();
        if (!StringUtils.hasText(contrasena)) {
            errores.rejectValue("contrasena", "enBlanco", "La contraseña no puede tener solo espacios.");
        } else if (contrasena.getBytes(StandardCharsets.UTF_8).length > MAXIMO_BYTES_BCRYPT) {
            errores.rejectValue("contrasena", "muyLarga",
                    "La contraseña es muy larga. Use menos tildes o símbolos especiales.");
        }
        if (!contrasena.equals(formulario.getConfirmarContrasena())) {
            errores.rejectValue("confirmarContrasena", "diferente", "Las contraseñas no coinciden.");
        }
    }
}
