package ar.edu.centro8.ps.tif.exception;

/**
 * Excepción lanzada ante la violación de una regla de negocio (HTTP 409).
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
