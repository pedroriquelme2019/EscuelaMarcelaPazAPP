package cl.mpaz.academico.repository;

import cl.mpaz.academico.model.Informe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InformeRepository extends JpaRepository<Informe, Long> {

    List<Informe> findAllByOrderByFechaSolicitudDesc();
}
