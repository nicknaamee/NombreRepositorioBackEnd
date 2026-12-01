package cl.duoc.tienda.exception;

/**
 * Excepcion lanzada cuando un recurso solicitado (producto, categoria, usuario o boleta) no existe.
 * El GlobalExceptionHandler la traduce a HTTP 404 Not Found.
 */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
