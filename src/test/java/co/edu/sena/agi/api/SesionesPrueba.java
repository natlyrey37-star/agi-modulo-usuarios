package co.edu.sena.agi.api;

import co.edu.sena.agi.config.SesionInterceptor;
import co.edu.sena.agi.dto.UsuarioSesion;
import co.edu.sena.agi.seguridad.ApiSeguridadInterceptor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * Datos y utilidades comunes a las pruebas de los servicios web de la versión 6.0.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
final class SesionesPrueba {

    /** Sesión de la cuenta de administración inicial. */
    static final UsuarioSesion ADMINISTRADOR =
            new UsuarioSesion(1, "Administrador", "admin@agi.com", "administrador");

    /** Sesión de una persona adulta mayor registrada desde la aplicación. */
    static final UsuarioSesion USUARIO =
            new UsuarioSesion(2, "Luis Alberto", "luis.moreno@correo.com", "usuario");

    private SesionesPrueba() {
    }

    /**
     * Arma MockMvc con el controlador, el manejador de errores y el interceptor de seguridad,
     * igual que en la aplicación real.
     *
     * @param controlador controlador que se prueba
     * @return MockMvc listo para enviar peticiones
     */
    static MockMvc crearMockMvc(Object controlador) {
        return MockMvcBuilders.standaloneSetup(controlador)
                .setControllerAdvice(new ManejadorErroresApi())
                .addMappedInterceptors(new String[] {"/api/**"}, new ApiSeguridadInterceptor())
                .build();
    }

    /**
     * Agrega la sesión a la petición.
     *
     * @param peticion      petición de MockMvc
     * @param usuarioSesion persona conectada
     * @return la misma petición con la sesión
     */
    static MockHttpServletRequestBuilder conSesion(MockHttpServletRequestBuilder peticion,
                                                   UsuarioSesion usuarioSesion) {
        return peticion.sessionAttr(SesionInterceptor.ATRIBUTO_USUARIO_SESION, usuarioSesion);
    }
}
