package cl.mpaz.academico.dto;

import cl.mpaz.academico.model.Informe;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Se usa para recibir (POST) y para responder. Si el docente respondió sin conexión,
 * el POST puede traer ya el contenido y enviado = true.
 */
public record InformeDto(
        Long id,

        @NotBlank(message = "Falta la asignatura del informe")
        @Size(max = 60, message = "La asignatura es muy larga")
        String asignatura,

        @Size(max = 300, message = "Las indicaciones pueden tener máximo 300 caracteres")
        String indicaciones,

        @NotBlank(message = "Falta quién solicita el informe")
        @Size(max = 60, message = "El nombre es muy largo")
        String solicitadoPor,

        Long fechaSolicitud,

        @Size(max = 10000, message = "El informe es muy largo")
        String contenido,

        @Size(max = 60, message = "El nombre es muy largo")
        String respondidoPor,

        Long fechaRespuesta,

        boolean enviado
) {
    public static InformeDto desde(Informe i) {
        return new InformeDto(
                i.getId(),
                i.getAsignatura(),
                i.getIndicaciones(),
                i.getSolicitadoPor(),
                i.getFechaSolicitud(),
                i.getContenido(),
                i.getRespondidoPor(),
                i.getFechaRespuesta(),
                i.isEnviado()
        );
    }
}
