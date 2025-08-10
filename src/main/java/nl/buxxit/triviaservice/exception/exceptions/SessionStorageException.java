package nl.buxxit.triviaservice.exception.exceptions;

/**
 * Thrown when Redis/session storage operations fail
 */
public class SessionStorageException extends RuntimeException {
    public SessionStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
