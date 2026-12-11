package cl.mpaz.academico.repository;

import cl.mpaz.academico.model.Entrega;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EntregaRepository extends JpaRepository<Entrega, Long> {

    List<Entrega> findAllByOrderByFechaEntregaDesc();

    List<Entrega> findByEstudianteEmailOrderByFechaEntregaDesc(String estudianteEmail);

    boolean existsByEstudianteEmailAndAsignaturaAndUnidadTituloAndTareaTitulo(
            String estudianteEmail, String asignatura, String unidadTitulo, String tareaTitulo);
}
