package cl.duoc.tienda.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepcion para reglas de negocio (ej: stock insuficiente, email duplicado, auto-eliminacion).
 * Permite indicar el codigo HTTP adecuado (400 Bad Request o 409 Conflict).
 */
public class NegocioException extends RuntimeException {

    private final HttpStatus status;

    public NegocioException(String mensaje) {
        this(mensaje, HttpStatus.BAD_REQUEST);
    }

    public NegocioException(String mensaje, HttpStatus status) {
        super(mensaje);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
