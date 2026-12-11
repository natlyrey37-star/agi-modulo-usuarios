package co.edu.sena.agi.dto;

import co.edu.sena.agi.modelo.Usuario;
import java.time.LocalDate;

/**
 * Usuario tal como lo entrega el servicio web de administración de usuarios.
 * Nunca incluye la contraseña ni su hash.
 *
 * @param idUsuario       id del usuario
 * @param nombres         nombres
 * @param apellidos       apellidos
 * @param cedula          número de cédula
 * @param correo          correo con el que inicia sesión
 * @param fechaNacimiento fecha de nacimiento (AAAA-MM-DD)
 * @param rol             "administrador" o "usuario"
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
public record UsuarioDto(Integer idUsuario, String nombres, String apellidos, String cedula,
                         String correo, LocalDate fechaNacimiento, String rol) {

    /**
     * Convierte la entidad en el objeto que se envía como JSON.
     *
     * @param usuario entidad leída de la base de datos
     * @return datos públicos del usuario
     */
    public static UsuarioDto desdeEntidad(Usuario usuario) {
        return new UsuarioDto(usuario.getIdUsuario(), usuario.getNombres(), usuario.getApellidos(),
                usuario.getCedula(), usuario.getCorreo(), usuario.getFechaNacimiento(), usuario.getRol());
    }
}
