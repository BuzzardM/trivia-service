package nl.buxxit.triviaservice.exception;

import lombok.extern.slf4j.Slf4j;
import nl.buxxit.triviaservice.exception.exceptions.QuestionProviderException;
import nl.buxxit.triviaservice.exception.exceptions.SessionNotFoundException;
import nl.buxxit.triviaservice.exception.exceptions.SessionStorageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(QuestionProviderException.class)
    public ResponseEntity<Map<String, Object>> handleQuestionProviderException(QuestionProviderException ex) {
        log.error("Question provider error: {}", ex.getMessage(), ex);

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of(
                        "error", "Question Provider Unavailable",
                        "message", "Unable to fetch questions at this time. Please try again later.",
                        "timestamp", LocalDateTime.now()
                ));
    }

    @ExceptionHandler(SessionNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleSessionNotFoundException(SessionNotFoundException ex) {
        log.warn("Session not found: {}", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "error", "Session Not Found",
                        "message", ex.getMessage(),
                        "timestamp", LocalDateTime.now()
                ));
    }

    @ExceptionHandler(SessionStorageException.class)
    public ResponseEntity<Map<String, Object>> handleSessionStorageException(SessionStorageException ex) {
        log.error("Session storage error: {}", ex.getMessage(), ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "error", "Session Storage Unavailable",
                        "message", "Unable to process your session. Please try again later.",
                        "timestamp", LocalDateTime.now()
                ));
    }
}