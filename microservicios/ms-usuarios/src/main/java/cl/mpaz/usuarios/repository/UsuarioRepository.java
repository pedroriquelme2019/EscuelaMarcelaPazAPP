package cl.mpaz.usuarios.repository;

import cl.mpaz.usuarios.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Spring Data arma las consultas solo con el nombre del método. */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRol(String rol);

    List<Usuario> findByRolOrderByNombreAsc(String rol);

    List<Usuario> findAllByOrderByRolAscNombreAsc();
}
