package cl.mpaz.academico.exception;

import cl.mpaz.academico.dto.RespuestaError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

/** Todas las respuestas de error salen con el mismo formato: {status, error, mensaje}. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<RespuestaError> manejarNegocio(ApiException ex) {
        return responder(ex.getStatus(), ex.getMessage());
    }

    /** Falla de @Valid: se juntan los mensajes de los campos malos. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RespuestaError> manejarValidacion(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(Collectors.joining(". "));
        return responder(HttpStatus.BAD_REQUEST, mensaje.isBlank() ? "Datos inválidos" : mensaje);
    }

    /** Respaldo por si dos teléfonos suben la misma entrega al mismo tiempo (choca con la restricción única). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<RespuestaError> manejarDuplicado(DataIntegrityViolationException ex) {
        return responder(HttpStatus.CONFLICT, "El registro ya existe");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RespuestaError> manejarJsonInvalido(HttpMessageNotReadableException ex) {
        return responder(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es un JSON válido");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<RespuestaError> manejarParametroFaltante(MissingServletRequestParameterException ex) {
        return responder(HttpStatus.BAD_REQUEST, "Falta el parámetro '" + ex.getParameterName() + "'");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<RespuestaError> manejarTipoInvalido(MethodArgumentTypeMismatchException ex) {
        return responder(HttpStatus.BAD_REQUEST, "El parámetro '" + ex.getName() + "' no tiene un valor válido");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<RespuestaError> manejarOtros(Exception ex) {
        // errores propios de Spring (ruta que no existe, método no permitido, etc.): se respeta su código
        if (ex instanceof ErrorResponse errorSpring) {
            HttpStatus status = HttpStatus.resolve(errorSpring.getStatusCode().value());
            if (status != null) {
                return responder(status, status.getReasonPhrase());
            }
        }
        log.error("Error no controlado", ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
    }

    private ResponseEntity<RespuestaError> responder(HttpStatus status, String mensaje) {
        return ResponseEntity.status(status)
                .body(new RespuestaError(status.value(), status.getReasonPhrase(), mensaje));
    }
}
