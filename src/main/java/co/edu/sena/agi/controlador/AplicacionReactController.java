package co.edu.sena.agi.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Entrega el front-end en React (versión 4.0), compilado en static/app.
 * <p>
 * React Router maneja la navegación en el navegador, pero si la persona recarga la
 * página o escribe la dirección (por ejemplo /agi/app/guias/2), la petición llega al
 * servidor. Este controlador responde con el mismo index.html para que React muestre
 * la pantalla correcta. Los archivos .js y .css siguen saliendo como recursos estáticos.
 * </p>
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 4.0
 */
@Controller
public class AplicacionReactController {

    /**
     * Rutas de las pantallas del front-end (las mismas que define App.jsx).
     *
     * @return reenvío interno al index.html de la aplicación React
     */
    @GetMapping({"/app", "/app/", "/app/login", "/app/registro", "/app/error-acceso", "/app/guias/{idGuia}"})
    public String abrirAplicacion() {
        return "forward:/app/index.html";
    }
}
