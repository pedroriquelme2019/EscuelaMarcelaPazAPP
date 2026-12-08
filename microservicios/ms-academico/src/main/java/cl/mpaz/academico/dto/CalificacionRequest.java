package cl.mpaz.academico.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CalificacionRequest(
        @NotNull(message = "Falta la nota")
        @DecimalMin(value = "1.0", message = "La nota mínima es 1.0")
        @DecimalMax(value = "7.0", message = "La nota máxima es 7.0")
        Double calificacion,

        @Size(max = 300, message = "La observación puede tener máximo 300 caracteres")
        String observacion
) {
}
