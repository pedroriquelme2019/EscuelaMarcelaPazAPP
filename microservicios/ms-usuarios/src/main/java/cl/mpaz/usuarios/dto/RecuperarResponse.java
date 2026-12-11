package cl.mpaz.usuarios.dto;

/**
 * Para la demo el código se devuelve en la respuesta y la app lo muestra en una notificación.
 * En un sistema real se mandaría por correo y aquí solo iría el mensaje.
 */
public record RecuperarResponse(String mensaje, String codigo) {
}
