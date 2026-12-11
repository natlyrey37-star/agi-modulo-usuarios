package co.edu.sena.agi.seguridad;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca un servicio web (o un controlador completo) que solo se puede usar después de
 * iniciar sesión, con cualquier rol. Lo revisa {@link ApiSeguridadInterceptor}.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface RequiereSesion {
}
