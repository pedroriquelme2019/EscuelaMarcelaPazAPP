package cl.mpaz.academico.dto;

import cl.mpaz.academico.model.Unidad;

public record UnidadDto(Integer id, Integer asignaturaId, String titulo, boolean habilitada) {

    public static UnidadDto desde(Unidad u) {
        return new UnidadDto(u.getId(), u.getAsignatura().getId(), u.getTitulo(), u.isHabilitada());
    }
}
