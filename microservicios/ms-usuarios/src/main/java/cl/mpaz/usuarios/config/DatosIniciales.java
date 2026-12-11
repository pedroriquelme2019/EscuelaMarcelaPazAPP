package cl.mpaz.usuarios.config;

import cl.mpaz.usuarios.model.Rol;
import cl.mpaz.usuarios.model.Usuario;
import cl.mpaz.usuarios.repository.UsuarioRepository;
import cl.mpaz.usuarios.service.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Carga las cuentas de prueba la primera vez (tabla vacía).
 * Son las mismas que tiene Room en la app. Contraseña de todas: 123456
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    public static final String PASSWORD_DEMO = "123456";
    private static final Logger log = LoggerFactory.getLogger(DatosIniciales.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DatosIniciales(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }
        List<Usuario> usuarios = List.of(
                estudiante("Ana García", "ana.garcia@emp.cl"),
                estudiante("Carlos López", "carlos.lopez@emp.cl"),
                estudiante("María Torres", "maria.torres@emp.cl"),
                estudiante("Juan Pérez", "juan.perez@emp.cl"),
                estudiante("Sofía Muñoz", "sofia.munoz@emp.cl"),
                apoderado("Patricia García", "patricia.garcia@apoderado.cl", "ana.garcia@emp.cl"),
                docente("Profesora Carolina Rojas", "profesor@docente.cl"),
                usuario("Jefa UTP", "utp@utp.cl", Rol.UTP),
                usuario("Administrador MPAZ", "admin@admin.cl", Rol.ADMINISTRADOR)
        );
        usuarioRepository.saveAll(usuarios);
        log.info("Se cargaron {} usuarios de prueba (contraseña {})", usuarios.size(), PASSWORD_DEMO);
    }

    private Usuario usuario(String nombre, String email, Rol rol) {
        return new Usuario(nombre, email, rol.getNombre(), passwordEncoder.encode(PASSWORD_DEMO));
    }

    private Usuario estudiante(String nombre, String email) {
        Usuario u = usuario(nombre, email, Rol.ESTUDIANTE);
        u.setCurso(UsuarioService.CURSO_POR_DEFECTO);
        return u;
    }

    private Usuario docente(String nombre, String email) {
        Usuario u = usuario(nombre, email, Rol.DOCENTE);
        u.setCurso(UsuarioService.CURSO_POR_DEFECTO);
        return u;
    }

    private Usuario apoderado(String nombre, String email, String emailPupilo) {
        Usuario u = usuario(nombre, email, Rol.APODERADO);
        u.setEmailPupilo(emailPupilo);
        return u;
    }
}
