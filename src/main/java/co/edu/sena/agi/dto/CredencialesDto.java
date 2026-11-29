package co.edu.sena.agi.dto;

/**
 * Datos que envía el front-end en React para iniciar sesión.
 * <p>
 * Llega en formato JSON: {@code {"correo": "...", "contrasena": "..."}}.
 * </p>
 *
 * @param correo     correo escrito por la persona
 * @param contrasena contraseña escrita por la persona
 * @author Andrea Nathaly Rey Castiblanco
 * @version 4.0
 */
public record CredencialesDto(String correo, String contrasena) {
}
