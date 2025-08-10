package nl.buxxit.triviaservice.exception.exceptions;

/**
 * Thrown when a quiz session is not found or has expired
 */
public class SessionNotFoundException extends RuntimeException {
    public SessionNotFoundException(String sessionId) {
        super("Session not found or expired: " + sessionId);
    }
}
