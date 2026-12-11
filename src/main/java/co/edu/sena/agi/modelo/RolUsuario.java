package co.edu.sena.agi.modelo;

import java.util.List;

/**
 * Roles que puede tener una cuenta de AGI. Son los mismos valores que admite la columna
 * {@code usuario.rol} (restricción CHECK del script de la base de datos).
 * <ul>
 *   <li>{@link #ADMINISTRADOR}: gestiona usuarios, categorías, guías y pasos.</li>
 *   <li>{@link #USUARIO}: la persona adulta mayor que recorre las guías desde la aplicación.</li>
 * </ul>
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
public final class RolUsuario {

    /** Rol con permisos de administración. */
    public static final String ADMINISTRADOR = "administrador";

    /** Rol de las personas que se registran desde la aplicación. */
    public static final String USUARIO = "usuario";

    /** Valores permitidos, en el orden en que se muestran. */
    public static final List<String> VALORES = List.of(ADMINISTRADOR, USUARIO);

    /** Clase de constantes: no se crean objetos de ella. */
    private RolUsuario() {
    }
}
