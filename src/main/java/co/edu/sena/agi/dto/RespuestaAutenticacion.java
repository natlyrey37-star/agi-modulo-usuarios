package co.edu.sena.agi.dto;

/**
 * Respuesta de los servicios web de registro e inicio de sesión cuando todo sale bien.
 * <p>
 * En formato JSON: {@code {"mensaje": "Autenticación satisfactoria.", "usuario": {...}}}.
 * El usuario nunca incluye la contraseña ni su hash.
 * </p>
 *
 * @param mensaje resultado de la operación, para mostrarlo a la persona
 * @param usuario datos básicos de la cuenta
 * @author Andrea Nathaly Rey Castiblanco
 * @version 5.0
 */
public record RespuestaAutenticacion(String mensaje, UsuarioSesion usuario) {
}
