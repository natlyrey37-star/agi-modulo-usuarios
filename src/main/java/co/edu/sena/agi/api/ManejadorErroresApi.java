package co.edu.sena.agi.api;

import co.edu.sena.agi.excepcion.DatoDuplicadoException;
import co.edu.sena.agi.excepcion.RecursoNoEncontradoException;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Convierte los errores de la API en respuestas JSON con el formato estándar
 * ProblemDetail (RFC 9457), para que el programa que consume el servicio sepa qué pasó.
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 5.0
 */
@RestControllerAdvice(basePackages = "co.edu.sena.agi.api")
public class ManejadorErroresApi {

    /**
     * La guía pedida no existe: responde 404.
     *
     * @param excepcion error con el mensaje
     * @return cuerpo JSON del error
     */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail manejarRecursoNoEncontrado(RecursoNoEncontradoException excepcion) {
        ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, excepcion.getMessage());
        detalle.setTitle("Recurso no encontrado");
        return detalle;
    }

    /**
     * Un parámetro no tiene el tipo esperado (por ejemplo, /api/guias/abc): responde 400.
     *
     * @param excepcion error de conversión de Spring
     * @return cuerpo JSON del error
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail manejarParametroInvalido(MethodArgumentTypeMismatchException excepcion) {
        ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "El parámetro '" + excepcion.getName() + "' debe ser un número entero.");
        detalle.setTitle("Parámetro inválido");
        return detalle;
    }

    /**
     * El cuerpo de la petición no se pudo leer: JSON mal escrito, vacío o con una fecha que no
     * existe. Responde 400.
     *
     * @param excepcion error de lectura de Spring
     * @return cuerpo JSON del error
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail manejarJsonInvalido(HttpMessageNotReadableException excepcion) {
        ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "No se pudo leer el JSON de la petición. Revise que esté completo y que las fechas "
                        + "tengan el formato AAAA-MM-DD.");
        detalle.setTitle("JSON inválido");
        return detalle;
    }

    /**
     * Un dato que debe ser único ya existe (cédula o correo): responde 409 e indica el campo.
     *
     * @param excepcion error con el campo repetido y el mensaje
     * @return cuerpo JSON del error
     */
    @ExceptionHandler(DatoDuplicadoException.class)
    public ProblemDetail manejarDatoDuplicado(DatoDuplicadoException excepcion) {
        ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, excepcion.getMessage());
        detalle.setTitle("Dato repetido");
        detalle.setProperty("errores", Map.of(excepcion.getCampo(), excepcion.getMessage()));
        return detalle;
    }

    /**
     * La base de datos rechazó el registro. Pasa si dos personas envían la misma cédula o el mismo
     * correo en el mismo instante: las dos superan la revisión, pero MySQL solo guarda una.
     *
     * @param excepcion error de la base de datos
     * @return cuerpo JSON del error 409
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail manejarErrorIntegridad(DataIntegrityViolationException excepcion) {
        ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "La cédula o el correo ya están registrados.");
        detalle.setTitle("Dato repetido");
        return detalle;
    }
}
