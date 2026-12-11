package co.edu.sena.agi.seguridad;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.sena.agi.config.SesionInterceptor;
import co.edu.sena.agi.dto.UsuarioSesion;
import co.edu.sena.agi.excepcion.AccesoDenegadoException;
import co.edu.sena.agi.excepcion.NoAutenticadoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.method.HandlerMethod;

/**
 * Pruebas del interceptor que revisa los permisos de los servicios web.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@DisplayName("Interceptor de seguridad de la API")
class ApiSeguridadInterceptorTest {

    /** Controlador de mentira con un método de cada tipo. */
    static class ControladorEjemplo {
        public void publico() {
        }

        @RequiereSesion
        public void conSesion() {
        }

        @RequiereAdministrador
        public void soloAdministrador() {
        }
    }

    private final ApiSeguridadInterceptor interceptor = new ApiSeguridadInterceptor();
    private MockHttpServletRequest request;
    private final MockHttpServletResponse response = new MockHttpServletResponse();

    @BeforeEach
    void prepararPeticion() {
        request = new MockHttpServletRequest();
    }

    @Test
    @DisplayName("Un servicio sin anotación es público")
    void servicioPublico() throws Exception {
        assertTrue(interceptor.preHandle(request, response, metodo("publico")));
    }

    @Test
    @DisplayName("@RequiereSesion sin sesión lanza NoAutenticadoException (401)")
    void requiereSesionSinSesion() {
        assertThrows(NoAutenticadoException.class,
                () -> interceptor.preHandle(request, response, metodo("conSesion")));
    }

    @Test
    @DisplayName("@RequiereSesion acepta cualquier rol")
    void requiereSesionConRolUsuario() throws Exception {
        iniciarSesion("usuario");
        assertTrue(interceptor.preHandle(request, response, metodo("conSesion")));
    }

    @Test
    @DisplayName("@RequiereAdministrador rechaza el rol usuario (403)")
    void requiereAdministradorConRolUsuario() {
        iniciarSesion("usuario");
        assertThrows(AccesoDenegadoException.class,
                () -> interceptor.preHandle(request, response, metodo("soloAdministrador")));
    }

    @Test
    @DisplayName("@RequiereAdministrador acepta el rol administrador")
    void requiereAdministradorConAdministrador() throws Exception {
        iniciarSesion("administrador");
        assertTrue(interceptor.preHandle(request, response, metodo("soloAdministrador")));
    }

    private void iniciarSesion(String rol) {
        request.getSession().setAttribute(SesionInterceptor.ATRIBUTO_USUARIO_SESION,
                new UsuarioSesion(1, "Prueba", "prueba@correo.com", rol));
    }

    private HandlerMethod metodo(String nombre) throws NoSuchMethodException {
        return new HandlerMethod(new ControladorEjemplo(), nombre);
    }
}
