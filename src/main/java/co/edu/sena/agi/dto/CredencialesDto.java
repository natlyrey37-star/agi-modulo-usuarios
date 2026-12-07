package co.edu.sena.agi.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos que recibe el servicio web de inicio de sesión: un usuario y una contraseña.
 * <p>
 * Llegan en formato JSON: {@code {"usuario": "nombre@correo.com", "contrasena": "..."}}.
 * En AGI el usuario es el correo con el que la persona se registró; por eso también se
 * acepta el nombre {@code correo}, que era el de la versión 4.0.
 * </p>
 *
 * @param usuario    correo con el que se registró la persona
 * @param contrasena contraseña escrita por la persona
 * @author Andrea Nathaly Rey Castiblanco
 * @version 5.0
 */
public record CredencialesDto(
        @JsonAlias("correo")
        @NotBlank(message = "Escriba el usuario.")
        @Size(max = 100, message = "El usuario no puede superar 100 caracteres.")
        String usuario,

        @NotBlank(message = "Escriba la contraseña.")
        @Size(max = 50, message = "La contraseña no puede superar 50 caracteres.")
        String contrasena) {
}
