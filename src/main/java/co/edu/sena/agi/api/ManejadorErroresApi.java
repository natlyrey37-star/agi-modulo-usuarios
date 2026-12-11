package co.edu.sena.agi.api;

import co.edu.sena.agi.excepcion.AccesoDenegadoException;
import co.edu.sena.agi.excepcion.DatoDuplicadoException;
import co.edu.sena.agi.excepcion.NoAutenticadoException;
import co.edu.sena.agi.excepcion.OperacionNoPermitidaException;
import co.edu.sena.agi.excepcion.RecursoNoEncontradoException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Convierte los errores de la API en respuestas JSON con el formato estándar
 * ProblemDetail (RFC 9457), para que el programa que consume el servicio sepa qué pasó.
 * <p>
 * Todos los servicios web reutilizan este manejador, así que los errores tienen siempre la
 * misma forma: {@code type}, {@code title}, {@code status}, {@code detail} e {@code instance},
 * más {@code errores} cuando el problema está en campos concretos.
 * </p>
 *
 * <table>
 *   <caption>Códigos que responde la API</caption>
 *   <tr><th>Código</th><th>Cuándo</th></tr>
 *   <tr><td>400</td><td>Datos inválidos, JSON mal escrito o parámetro con tipo errado</td></tr>
 *   <tr><td>401</td><td>El servicio exige sesión y no la hay</td></tr>
 *   <tr><td>403</td><td>La cuenta no tiene el rol que exige el servicio</td></tr>
 *   <tr><td>404</td><td>El recurso pedido no existe</td></tr>
 *   <tr><td>409</td><td>Dato repetido o regla del negocio que impide la operación</td></tr>
 *   <tr><td>415</td><td>El cuerpo no se envió como application/json</td></tr>
 * </table>
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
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

    /**
     * Los datos del cuerpo no cumplen las validaciones ({@code @Valid}): responde 400 con un
     * mensaje por campo.
     *
     * @param excepcion errores de validación
     * @return cuerpo JSON del error con el mapa "errores"
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail manejarDatosInvalidos(MethodArgumentNotValidException excepcion) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : excepcion.getBindingResult().getFieldErrors()) {
            // Si un campo tiene varios errores se deja solo el primero
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Revise los datos marcados.");
        detalle.setTitle("Datos inválidos");
        detalle.setProperty("errores", errores);
        return detalle;
    }

    /**
     * El servicio exige sesión y no la hay: responde 401.
     *
     * @param excepcion error lanzado por el interceptor de seguridad
     * @return cuerpo JSON del error
     */
    @ExceptionHandler(NoAutenticadoException.class)
    public ProblemDetail manejarNoAutenticado(NoAutenticadoException excepcion) {
        ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, excepcion.getMessage());
        detalle.setTitle("Sin sesión");
        return detalle;
    }

    /**
     * La cuenta no tiene el rol que exige el servicio: responde 403.
     *
     * @param excepcion error lanzado por el interceptor de seguridad
     * @return cuerpo JSON del error
     */
    @ExceptionHandler(AccesoDenegadoException.class)
    public ProblemDetail manejarAccesoDenegado(AccesoDenegadoException excepcion) {
        ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, excepcion.getMessage());
        detalle.setTitle("Acceso denegado");
        return detalle;
    }

    /**
     * La petición rompe una regla del negocio (por ejemplo, borrar una categoría con guías):
     * responde 409.
     *
     * @param excepcion error con el mensaje de la regla
     * @return cuerpo JSON del error
     */
    @ExceptionHandler(OperacionNoPermitidaException.class)
    public ProblemDetail manejarOperacionNoPermitida(OperacionNoPermitidaException excepcion) {
        ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, excepcion.getMessage());
        detalle.setTitle("Operación no permitida");
        return detalle;
    }

    /**
     * El cuerpo no llegó como JSON: responde 415.
     *
     * @param excepcion error de Spring con el tipo recibido
     * @return cuerpo JSON del error
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ProblemDetail manejarTipoNoSoportado(HttpMediaTypeNotSupportedException excepcion) {
        ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Envíe los datos en formato JSON (encabezado Content-Type: application/json).");
        detalle.setTitle("Formato no soportado");
        return detalle;
    }
}
