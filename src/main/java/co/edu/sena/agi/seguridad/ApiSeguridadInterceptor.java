package co.edu.sena.agi.seguridad;

import co.edu.sena.agi.config.SesionInterceptor;
import co.edu.sena.agi.dto.UsuarioSesion;
import co.edu.sena.agi.excepcion.AccesoDenegadoException;
import co.edu.sena.agi.excepcion.NoAutenticadoException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.annotation.Annotation;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Revisa los permisos antes de ejecutar cada servicio web de la API.
 * <p>
 * Cada método del controlador declara lo que exige con una anotación:
 * </p>
 * <ul>
 *   <li>Sin anotación: servicio público (consultar guías, registrarse, iniciar sesión).</li>
 *   <li>{@link RequiereSesion}: hay que haber iniciado sesión (por ejemplo, el progreso).</li>
 *   <li>{@link RequiereAdministrador}: hay que haber iniciado sesión con el rol administrador.</li>
 * </ul>
 * <p>
 * Si no se cumple, lanza una excepción que {@code ManejadorErroresApi} convierte en una
 * respuesta JSON 401 (sin sesión) o 403 (sin permiso). A diferencia de
 * {@link SesionInterceptor}, no redirige a otra página: quien consume una API espera un código
 * HTTP, no un HTML.
 * </p>
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
public class ApiSeguridadInterceptor implements HandlerInterceptor {

    /**
     * Se ejecuta antes de cada petición a /api/**.
     *
     * @return true para continuar con el servicio
     * @throws NoAutenticadoException  si el servicio exige sesión y no la hay
     * @throws AccesoDenegadoException si el servicio exige el rol administrador y la cuenta no lo tiene
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod metodo)) {
            // Archivos estáticos u otros manejadores: no aplica
            return true;
        }

        boolean exigeAdministrador = tieneAnotacion(metodo, RequiereAdministrador.class);
        boolean exigeSesion = exigeAdministrador || tieneAnotacion(metodo, RequiereSesion.class);
        if (!exigeSesion) {
            return true;
        }

        UsuarioSesion usuarioSesion = obtenerUsuarioSesion(request);
        if (usuarioSesion == null) {
            throw new NoAutenticadoException("Inicie sesión para usar este servicio.");
        }
        if (exigeAdministrador && !usuarioSesion.esAdministrador()) {
            throw new AccesoDenegadoException("Este servicio solo lo puede usar una cuenta de administrador.");
        }
        return true;
    }

    /** Busca la anotación en el método y, si no está, en la clase del controlador. */
    private boolean tieneAnotacion(HandlerMethod metodo, Class<? extends Annotation> anotacion) {
        return metodo.hasMethodAnnotation(anotacion) || metodo.getBeanType().isAnnotationPresent(anotacion);
    }

    /** Devuelve el usuario guardado en la sesión, o null si no hay sesión. */
    private UsuarioSesion obtenerUsuarioSesion(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion == null) {
            return null;
        }
        Object valor = sesion.getAttribute(SesionInterceptor.ATRIBUTO_USUARIO_SESION);
        return valor instanceof UsuarioSesion usuarioSesion ? usuarioSesion : null;
    }
}
