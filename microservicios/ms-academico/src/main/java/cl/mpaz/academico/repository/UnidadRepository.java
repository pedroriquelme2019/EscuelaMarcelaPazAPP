package cl.mpaz.academico.repository;

import cl.mpaz.academico.model.Unidad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UnidadRepository extends JpaRepository<Unidad, Integer> {

    List<Unidad> findAllByOrderByIdAsc();

    /** Navega la relación: unidad.asignatura.id */
    List<Unidad> findByAsignaturaIdOrderByIdAsc(Integer asignaturaId);
}
