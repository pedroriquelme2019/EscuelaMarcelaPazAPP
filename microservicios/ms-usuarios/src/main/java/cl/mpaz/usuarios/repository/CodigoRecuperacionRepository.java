package cl.mpaz.usuarios.repository;

import cl.mpaz.usuarios.model.CodigoRecuperacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CodigoRecuperacionRepository extends JpaRepository<CodigoRecuperacion, Long> {
    Optional<CodigoRecuperacion> findFirstByEmailAndCodigoAndUsadoFalseOrderByIdDesc(String email, String codigo);
}
