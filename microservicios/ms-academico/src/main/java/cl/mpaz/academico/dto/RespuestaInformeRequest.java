package cl.mpaz.academico.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RespuestaInformeRequest(
        @NotBlank(message = "El informe no puede ir vacío")
        @Size(max = 10000, message = "El informe es muy largo")
        String contenido,

        @NotBlank(message = "Falta quién responde el informe")
        @Size(max = 60, message = "El nombre es muy largo")
        String respondidoPor
) {
}
