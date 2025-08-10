package nl.buxxit.triviaservice.exception;

import nl.buxxit.triviaservice.exception.exceptions.QuestionProviderException;
import nl.buxxit.triviaservice.exception.exceptions.SessionNotFoundException;
import nl.buxxit.triviaservice.exception.exceptions.SessionStorageException;
import nl.buxxit.triviaservice.testutil.TestDataFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    void shouldHandleQuestionProviderException() {
        // Given
        QuestionProviderException exception = new QuestionProviderException("OpenTDB API is down");

        // When
        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleQuestionProviderException(exception);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        Assertions.assertNotNull(response.getBody());
        TestDataFactory.assertErrorResponse(response.getBody(),
                "Question Provider Unavailable",
                "Unable to fetch questions at this time. Please try again later.");
    }

    @Test
    void shouldHandleSessionNotFoundException() {
        // Given
        SessionNotFoundException exception = new SessionNotFoundException("test-session-123");

        // When
        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleSessionNotFoundException(exception);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        Assertions.assertNotNull(response.getBody());
        TestDataFactory.assertErrorResponse(response.getBody(),
                "Session Not Found",
                "Session not found or expired: test-session-123");
    }

    @Test
    void shouldHandleSessionStorageException() {
        // Given
        SessionStorageException exception = new SessionStorageException("Redis connection failed",
                new RuntimeException("Connection timeout"));

        // When
        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleSessionStorageException(exception);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        Assertions.assertNotNull(response.getBody());
        TestDataFactory.assertErrorResponse(response.getBody(),
                "Session Storage Unavailable",
                "Unable to process your session. Please try again later.");
    }
}