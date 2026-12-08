package cl.mpaz.usuarios.dto;

/** Formato de error igual en los dos microservicios: la app lee el campo "mensaje". */
public record RespuestaError(int status, String error, String mensaje) {
}
