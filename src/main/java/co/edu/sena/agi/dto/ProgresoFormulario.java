package co.edu.sena.agi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Datos que recibe el servicio web para registrar el avance en una guía.
 * En formato JSON: {@code {"estado": "completada"}}.
 *
 * @param estado "pendiente", "en curso" o "completada"
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
public record ProgresoFormulario(
        @NotBlank(message = "Escriba el estado del avance.")
        @Pattern(regexp = "^(pendiente|en curso|completada)$",
                message = "El estado debe ser pendiente, en curso o completada.")
        String estado) {
}
