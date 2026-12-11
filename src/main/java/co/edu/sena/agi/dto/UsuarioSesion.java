package co.edu.sena.agi.dto;

import co.edu.sena.agi.modelo.RolUsuario;
import co.edu.sena.agi.modelo.Usuario;
import java.io.Serializable;

/**
 * Datos mínimos del usuario que se guardan en la sesión HTTP al iniciar sesión.
 * No incluye la contraseña ni el hash: solo lo necesario para saludar a la persona
 * y saber quién está conectado. Desde la versión 6.0 guarda también el rol, que el
 * interceptor de seguridad revisa antes de cada servicio web protegido.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
public class UsuarioSesion implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Integer idUsuario;
    private final String nombres;
    private final String correo;
    private final String rol;

    /**
     * Crea los datos de sesión de una persona con el rol "usuario".
     *
     * @param idUsuario id del usuario autenticado
     * @param nombres   nombres, para el saludo del encabezado
     * @param correo    correo con el que inició sesión
     */
    public UsuarioSesion(Integer idUsuario, String nombres, String correo) {
        this(idUsuario, nombres, correo, RolUsuario.USUARIO);
    }

    /**
     * @param idUsuario id del usuario autenticado
     * @param nombres   nombres, para el saludo del encabezado
     * @param correo    correo con el que inició sesión
     * @param rol       "administrador" o "usuario"
     */
    public UsuarioSesion(Integer idUsuario, String nombres, String correo, String rol) {
        this.idUsuario = idUsuario;
        this.nombres = nombres;
        this.correo = correo;
        this.rol = rol;
    }

    /**
     * Crea el objeto de sesión a partir de la entidad.
     *
     * @param usuario usuario que inició sesión
     * @return datos para guardar en la sesión
     */
    public static UsuarioSesion desdeUsuario(Usuario usuario) {
        return new UsuarioSesion(usuario.getIdUsuario(), usuario.getNombres(), usuario.getCorreo(),
                usuario.getRol());
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public String getNombres() {
        return nombres;
    }

    public String getCorreo() {
        return correo;
    }

    public String getRol() {
        return rol;
    }

    /**
     * @return true si la persona conectada es administradora
     */
    public boolean esAdministrador() {
        return RolUsuario.ADMINISTRADOR.equals(rol);
    }
}
