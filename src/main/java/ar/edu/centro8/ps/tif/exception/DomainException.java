package ar.edu.centro8.ps.tif.exception;

/**
 * Excepción lanzada ante la violación de una regla de dominio (HTTP 400).
 */
public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}
