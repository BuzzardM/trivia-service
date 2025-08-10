package nl.buxxit.triviaservice.exception.exceptions;

/**
 * Thrown when OpenTDB API is unavailable or returns an error
 */
public class QuestionProviderException extends RuntimeException {
    public QuestionProviderException(String message) {
        super(message);
    }

    public QuestionProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}
