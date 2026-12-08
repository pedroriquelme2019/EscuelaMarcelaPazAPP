package cl.mpaz.usuarios.service;

import cl.mpaz.usuarios.dto.CambioPasswordRequest;
import cl.mpaz.usuarios.dto.LoginRequest;
import cl.mpaz.usuarios.dto.MensajeResponse;
import cl.mpaz.usuarios.dto.RecuperarRequest;
import cl.mpaz.usuarios.dto.RecuperarResponse;
import cl.mpaz.usuarios.dto.RegistroRequest;
import cl.mpaz.usuarios.dto.RestablecerRequest;
import cl.mpaz.usuarios.dto.UsuarioRequest;
import cl.mpaz.usuarios.dto.UsuarioResponse;
import cl.mpaz.usuarios.exception.ApiException;
import cl.mpaz.usuarios.model.CodigoRecuperacion;
import cl.mpaz.usuarios.model.Rol;
import cl.mpaz.usuarios.model.Usuario;
import cl.mpaz.usuarios.repository.CodigoRecuperacionRepository;
import cl.mpaz.usuarios.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Lógica de negocio de las cuentas. Los controladores solo reciben y responden,
 * todas las reglas están acá.
 */
@Service
public class UsuarioService {

    public static final String CURSO_POR_DEFECTO = "2° Básico A";
    private static final long VIGENCIA_CODIGO_MS = 10 * 60 * 1000L; // 10 minutos

    private final UsuarioRepository usuarioRepository;
    private final CodigoRecuperacionRepository codigoRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom random = new SecureRandom();

    public UsuarioService(UsuarioRepository usuarioRepository,
                          CodigoRecuperacionRepository codigoRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.codigoRepository = codigoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------- Autenticación ----------

    @Transactional(readOnly = true)
    public UsuarioResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(normalizarCorreo(request.email()))
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ApiException.NoAutorizado("Correo o contraseña incorrectos"));
        if (!usuario.isActivo()) {
            throw new ApiException.Prohibido("La cuenta está desactivada, habla con el administrador");
        }
        return UsuarioResponse.desde(usuario);
    }

    /** Solo estudiantes y apoderados se registran solos; el personal lo crea el administrador. */
    @Transactional
    public UsuarioResponse registrar(RegistroRequest request) {
        String email = normalizarCorreo(request.email());
        Rol rol = Rol.desdeCorreo(email)
                .orElseThrow(() -> new ApiException.DatosInvalidos(
                        "Usa tu correo del colegio (" + Rol.dominiosValidos() + ")"));
        if (!rol.isAutoRegistro()) {
            throw new ApiException.Prohibido(
                    "Solo estudiantes y apoderados pueden registrarse. Las cuentas del personal las crea el administrador");
        }
        validarCorreoDisponible(email, null);

        Usuario nuevo = new Usuario(limpiarNombre(request.nombre()), email, rol.getNombre(),
                passwordEncoder.encode(request.password()));
        nuevo.setTelefono(textoONull(request.telefono()));
        aplicarDatosSegunRol(nuevo, rol, request.curso(), request.emailPupilo(), true);
        return UsuarioResponse.desde(usuarioRepository.save(nuevo));
    }

    /** Genera un código de 6 dígitos que vence en 10 minutos. */
    @Transactional
    public RecuperarResponse solicitarCodigo(RecuperarRequest request) {
        String email = normalizarCorreo(request.email());
        if (!usuarioRepository.existsByEmail(email)) {
            throw new ApiException.NoEncontrado("No existe una cuenta con ese correo");
        }
        String codigo = String.format("%06d", random.nextInt(1_000_000));
        codigoRepository.save(new CodigoRecuperacion(email, codigo, ahora() + VIGENCIA_CODIGO_MS));
        return new RecuperarResponse(
                "Código generado, vence en 10 minutos (en un sistema real llegaría por correo)", codigo);
    }

    @Transactional
    public MensajeResponse restablecerPassword(RestablecerRequest request) {
        String email = normalizarCorreo(request.email());
        CodigoRecuperacion codigo = codigoRepository
                .findFirstByEmailAndCodigoAndUsadoFalseOrderByIdDesc(email, request.codigo().trim())
                .filter(c -> c.getExpiraEn() >= ahora())
                .orElseThrow(() -> new ApiException.DatosInvalidos("El código no es válido o ya venció"));

        Usuario usuario = buscarPorCorreo(email);
        usuario.setPasswordHash(passwordEncoder.encode(request.nuevaPassword()));
        codigo.setUsado(true); // un código sirve una sola vez
        usuarioRepository.save(usuario);
        codigoRepository.save(codigo);
        return new MensajeResponse("Contraseña actualizada, ya puedes iniciar sesión");
    }

    // ---------- CRUD (administrador) y perfil ----------

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(String rol) {
        List<Usuario> usuarios;
        if (rol == null || rol.isBlank()) {
            usuarios = usuarioRepository.findAllByOrderByRolAscNombreAsc();
        } else {
            Rol filtro = Rol.desdeNombre(rol)
                    .orElseThrow(() -> new ApiException.DatosInvalidos("Rol desconocido: " + rol));
            usuarios = usuarioRepository.findByRolOrderByNombreAsc(filtro.getNombre());
        }
        return usuarios.stream().map(UsuarioResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.desde(buscarPorId(id));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorEmail(String email) {
        return UsuarioResponse.desde(buscarPorCorreo(normalizarCorreo(email)));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        String email = normalizarCorreo(request.email());
        Rol rol = rolCoherenteConCorreo(request.rol(), email);
        if (esVacio(request.password())) {
            throw new ApiException.DatosInvalidos("La contraseña es obligatoria para crear un usuario");
        }
        validarCorreoDisponible(email, null);

        Usuario nuevo = new Usuario(limpiarNombre(request.nombre()), email, rol.getNombre(),
                passwordEncoder.encode(request.password()));
        nuevo.setTelefono(textoONull(request.telefono()));
        aplicarDatosSegunRol(nuevo, rol, request.curso(), request.emailPupilo(), true);
        return UsuarioResponse.desde(usuarioRepository.save(nuevo));
    }

    /** Si la contraseña viene vacía se deja la que tenía. */
    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest request) {
        Usuario usuario = buscarPorId(id);
        String email = normalizarCorreo(request.email());
        Rol rol = rolCoherenteConCorreo(request.rol(), email);
        validarCorreoDisponible(email, id);
        if (esUnicoAdministrador(usuario) && rol != Rol.ADMINISTRADOR) {
            throw new ApiException.Conflicto("No se le puede quitar el rol al único administrador");
        }
        // el pupilo solo se vuelve a validar si lo cambiaron
        boolean cambioPupilo = !Objects.equals(correoOpcional(request.emailPupilo()), usuario.getEmailPupilo());

        usuario.setNombre(limpiarNombre(request.nombre()));
        usuario.setEmail(email);
        usuario.setRol(rol.getNombre());
        usuario.setTelefono(textoONull(request.telefono()));
        aplicarDatosSegunRol(usuario, rol, request.curso(), request.emailPupilo(), cambioPupilo);
        if (!esVacio(request.password())) {
            usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = buscarPorId(id);
        if (esUnicoAdministrador(usuario)) {
            throw new ApiException.Conflicto("No se puede eliminar al único administrador");
        }
        usuarioRepository.delete(usuario);
    }

    @Transactional
    public MensajeResponse cambiarPassword(Long id, CambioPasswordRequest request) {
        Usuario usuario = buscarPorId(id);
        if (!passwordEncoder.matches(request.passwordActual(), usuario.getPasswordHash())) {
            throw new ApiException.NoAutorizado("La contraseña actual no es correcta");
        }
        usuario.setPasswordHash(passwordEncoder.encode(request.passwordNueva()));
        usuarioRepository.save(usuario);
        return new MensajeResponse("Contraseña actualizada");
    }

    // ---------- Reglas de negocio ----------

    /** El rol tiene que calzar con el dominio del correo (ej: Docente -> @docente.cl). */
    private Rol rolCoherenteConCorreo(String nombreRol, String email) {
        Rol rol = Rol.desdeNombre(nombreRol)
                .orElseThrow(() -> new ApiException.DatosInvalidos("Rol desconocido: " + nombreRol));
        if (!email.endsWith(rol.getDominio())) {
            throw new ApiException.DatosInvalidos(
                    "Un usuario con rol " + rol.getNombre() + " debe tener correo " + rol.getDominio());
        }
        return rol;
    }

    /** Cada rol guarda solo los datos que le corresponden. */
    private void aplicarDatosSegunRol(Usuario usuario, Rol rol, String curso, String emailPupilo, boolean validarPupilo) {
        switch (rol) {
            case ESTUDIANTE, DOCENTE -> {
                usuario.setCurso(esVacio(curso) ? CURSO_POR_DEFECTO : curso.trim());
                usuario.setEmailPupilo(null);
            }
            case APODERADO -> {
                String pupilo = correoOpcional(emailPupilo);
                if (pupilo == null) {
                    throw new ApiException.DatosInvalidos("El apoderado debe indicar el correo de su pupilo");
                }
                if (!pupilo.endsWith(Rol.ESTUDIANTE.getDominio())) {
                    throw new ApiException.DatosInvalidos(
                            "El pupilo debe tener correo de estudiante (" + Rol.ESTUDIANTE.getDominio() + ")");
                }
                if (validarPupilo && !esEstudianteRegistrado(pupilo)) {
                    throw new ApiException.DatosInvalidos("No hay ningún estudiante registrado con el correo " + pupilo);
                }
                usuario.setCurso(null);
                usuario.setEmailPupilo(pupilo);
            }
            default -> {
                usuario.setCurso(null);
                usuario.setEmailPupilo(null);
            }
        }
    }

    private boolean esEstudianteRegistrado(String email) {
        return usuarioRepository.findByEmail(email)
                .map(u -> Rol.ESTUDIANTE.getNombre().equals(u.getRol()))
                .orElse(false);
    }

    private boolean esUnicoAdministrador(Usuario usuario) {
        String admin = Rol.ADMINISTRADOR.getNombre();
        return admin.equals(usuario.getRol()) && usuarioRepository.countByRol(admin) <= 1;
    }

    private void validarCorreoDisponible(String email, Long idActual) {
        usuarioRepository.findByEmail(email)
                .filter(existente -> !existente.getId().equals(idActual))
                .ifPresent(existente -> {
                    throw new ApiException.Conflicto("Ya existe una cuenta con el correo " + email);
                });
    }

    private Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ApiException.NoEncontrado("No existe el usuario con id " + id));
    }

    private Usuario buscarPorCorreo(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException.NoEncontrado("No existe una cuenta con el correo " + email));
    }

    /** Separado para poder cambiar la hora en las pruebas. */
    protected long ahora() {
        return System.currentTimeMillis();
    }

    // ---------- Ayudantes de texto ----------

    static String normalizarCorreo(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static String correoOpcional(String email) {
        return esVacio(email) ? null : normalizarCorreo(email);
    }

    private static String limpiarNombre(String nombre) {
        return nombre.trim().replaceAll("\\s+", " ");
    }

    private static String textoONull(String texto) {
        return esVacio(texto) ? null : texto.trim();
    }

    private static boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
