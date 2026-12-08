package cl.mpaz.academico.dto;

import jakarta.validation.constraints.NotNull;

/** Para habilitar o deshabilitar asignaturas y unidades (lo hace UTP). */
public record EstadoRequest(
        @NotNull(message = "Falta indicar si queda habilitada o no")
        Boolean habilitada
) {
}
