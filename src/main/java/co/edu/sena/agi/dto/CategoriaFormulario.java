package co.edu.sena.agi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos que recibe el servicio web para crear o renombrar una categoría.
 * En formato JSON: {@code {"nombreCategoria": "seguridad"}}.
 *
 * @param nombreCategoria nombre de la categoría
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
public record CategoriaFormulario(
        @NotBlank(message = "Escriba el nombre de la categoría.")
        @Size(max = 60, message = "El nombre de la categoría no puede superar 60 caracteres.")
        @Pattern(regexp = "^[\\p{L} ]*$", message = "El nombre de la categoría solo puede tener letras y espacios.")
        String nombreCategoria) {
}
