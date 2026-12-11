package cl.mpaz.usuarios.dto;

import cl.mpaz.usuarios.model.Usuario;

/** Lo que se devuelve de un usuario. Nunca incluye la contraseña (ni su hash). */
public record UsuarioResponse(
        Long id,
        String nombre,
        String email,
        String rol,
        String telefono,
        String curso,
        String emailPupilo,
        boolean activo
) {
    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(
                u.getId(),
                u.getNombre(),
                u.getEmail(),
                u.getRol(),
                u.getTelefono(),
                u.getCurso(),
                u.getEmailPupilo(),
                u.isActivo()
        );
    }
}
