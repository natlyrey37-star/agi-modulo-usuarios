package co.edu.sena.agi.config;

import co.edu.sena.agi.seguridad.ApiSeguridadInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración de Spring MVC propia de AGI.
 * <p>
 * Rutas públicas: /login, /registro, /app (front-end React) y /css.
 * Rutas protegidas: el panel y la administración de usuarios y guías (rol administrador).
 * </p>
 * <p>
 * La API (/api/**) tiene su propio interceptor: cada servicio declara con una anotación si es
 * público, si exige sesión o si exige el rol administrador.
 * </p>
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Registra los interceptores: el de sesión sobre las páginas de administración y el de
     * seguridad sobre los servicios web.
     *
     * @param registry registro de interceptores de Spring MVC
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SesionInterceptor())
                .addPathPatterns("/panel", "/usuarios", "/usuarios/**", "/guias", "/guias/**");
        registry.addInterceptor(new ApiSeguridadInterceptor())
                .addPathPatterns("/api/**");
    }

    /**
     * La documentación de la API es una página estática (Swagger UI). Estas rutas permiten
     * abrirla escribiendo solo /agi/documentacion-api, sin el nombre del archivo.
     *
     * @param registry registro de controladores de vista de Spring MVC
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/documentacion-api").setViewName("redirect:/documentacion-api/");
        registry.addViewController("/documentacion-api/").setViewName("forward:/documentacion-api/index.html");
    }
}
