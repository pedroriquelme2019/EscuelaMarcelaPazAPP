package cl.mpaz.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Lo usa el administrador para crear/editar usuarios y la app para actualizar el perfil propio.
 * La contraseña es obligatoria al crear; al editar, si viene vacía se mantiene la actual.
 */
public record UsuarioRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
        String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido")
        String email,

        @NotBlank(message = "El rol es obligatorio")
        String rol,

        @Size(min = 6, max = 30, message = "La contraseña debe tener entre 6 y 30 caracteres")
        String password,

        @Size(max = 20, message = "El teléfono es muy largo")
        String telefono,

        @Size(max = 30, message = "El curso es muy largo")
        String curso,

        @Size(max = 100, message = "El correo del pupilo es muy largo")
        String emailPupilo
) {
}
