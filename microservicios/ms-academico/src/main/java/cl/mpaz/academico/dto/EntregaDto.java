package cl.mpaz.academico.dto;

import cl.mpaz.academico.model.Entrega;
import cl.mpaz.academico.model.EstadoEntrega;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Se usa para recibir (POST) y para responder. En el POST el id viene vacío.
 * La calificación puede venir si el docente la puso sin conexión antes de que la entrega se subiera.
 */
public record EntregaDto(
        Long id,

        @NotBlank(message = "Falta el correo del estudiante")
        @Email(message = "El correo del estudiante no es válido")
        @Size(max = 100, message = "El correo es muy largo")
        String estudianteEmail,

        @NotBlank(message = "Falta el nombre del estudiante")
        @Size(max = 60, message = "El nombre es muy largo")
        String estudianteNombre,

        @NotBlank(message = "Falta la asignatura")
        @Size(max = 60, message = "La asignatura es muy larga")
        String asignatura,

        @NotBlank(message = "Falta la unidad")
        @Size(max = 100, message = "La unidad es muy larga")
        String unidadTitulo,

        @NotBlank(message = "Falta la tarea")
        @Size(max = 100, message = "La tarea es muy larga")
        String tareaTitulo,

        @Size(max = 2000, message = "La respuesta puede tener máximo 2000 caracteres")
        String respuestaTexto,

        @Size(max = 255, message = "El nombre del archivo es muy largo")
        String nombreArchivo,

        Long fechaEntrega,

        @DecimalMin(value = "1.0", message = "La nota mínima es 1.0")
        @DecimalMax(value = "7.0", message = "La nota máxima es 7.0")
        Double calificacion,

        @Size(max = 300, message = "La observación puede tener máximo 300 caracteres")
        String observacion,

        EstadoEntrega estado
) {
    public static EntregaDto desde(Entrega e) {
        return new EntregaDto(
                e.getId(),
                e.getEstudianteEmail(),
                e.getEstudianteNombre(),
                e.getAsignatura(),
                e.getUnidadTitulo(),
                e.getTareaTitulo(),
                e.getRespuestaTexto(),
                e.getNombreArchivo(),
                e.getFechaEntrega(),
                e.getCalificacion(),
                e.getObservacion(),
                e.getEstado()
        );
    }
}
