package cl.mpaz.academico.dto;

import cl.mpaz.academico.model.Asignatura;

public record AsignaturaDto(Integer id, String nombre, String descripcion, boolean habilitada) {

    public static AsignaturaDto desde(Asignatura a) {
        return new AsignaturaDto(a.getId(), a.getNombre(), a.getDescripcion(), a.isHabilitada());
    }
}
