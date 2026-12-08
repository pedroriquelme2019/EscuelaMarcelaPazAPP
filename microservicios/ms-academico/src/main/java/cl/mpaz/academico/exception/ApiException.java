package cl.mpaz.academico.exception;

import org.springframework.http.HttpStatus;

/**
 * Errores de negocio del microservicio (misma idea que AppException en la app).
 * Cada subclase sabe qué código HTTP le corresponde: el GlobalExceptionHandler
 * solo llama a getStatus() sin preguntar qué error es (polimorfismo).
 */
public abstract sealed class ApiException extends RuntimeException
        permits ApiException.NoEncontrado, ApiException.Conflicto, ApiException.DatosInvalidos,
        ApiException.NoAutorizado, ApiException.Prohibido {

    protected ApiException(String mensaje) {
        super(mensaje);
    }

    public abstract HttpStatus getStatus();

    /** 404: el recurso no existe. */
    public static final class NoEncontrado extends ApiException {
        public NoEncontrado(String mensaje) {
            super(mensaje);
        }

        @Override
        public HttpStatus getStatus() {
            return HttpStatus.NOT_FOUND;
        }
    }

    /** 409: choca con algo que ya existe (ej: correo repetido). */
    public static final class Conflicto extends ApiException {
        public Conflicto(String mensaje) {
            super(mensaje);
        }

        @Override
        public HttpStatus getStatus() {
            return HttpStatus.CONFLICT;
        }
    }

    /** 400: los datos no cumplen una regla de negocio. */
    public static final class DatosInvalidos extends ApiException {
        public DatosInvalidos(String mensaje) {
            super(mensaje);
        }

        @Override
        public HttpStatus getStatus() {
            return HttpStatus.BAD_REQUEST;
        }
    }

    /** 401: credenciales incorrectas. */
    public static final class NoAutorizado extends ApiException {
        public NoAutorizado(String mensaje) {
            super(mensaje);
        }

        @Override
        public HttpStatus getStatus() {
            return HttpStatus.UNAUTHORIZED;
        }
    }

    /** 403: el rol no tiene permiso para esa acción. */
    public static final class Prohibido extends ApiException {
        public Prohibido(String mensaje) {
            super(mensaje);
        }

        @Override
        public HttpStatus getStatus() {
            return HttpStatus.FORBIDDEN;
        }
    }
}
