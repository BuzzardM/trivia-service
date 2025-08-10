package nl.buxxit.triviaservice.service;

import nl.buxxit.triviaservice.config.SessionProperties;
import nl.buxxit.triviaservice.exception.exceptions.SessionNotFoundException;
import nl.buxxit.triviaservice.exception.exceptions.SessionStorageException;
import nl.buxxit.triviaservice.model.Question;
import nl.buxxit.triviaservice.model.QuestionResult;
import nl.buxxit.triviaservice.testutil.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    @Mock private RedisTemplate<String, List<Question>> redisTemplate;
    @Mock private ValueOperations<String, List<Question>> valueOperations;
    @Mock private SessionProperties sessionProperties;

    private SessionService sessionService;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        lenient().when(sessionProperties.getTtlSeconds()).thenReturn(300);
        sessionService = new SessionService(redisTemplate, sessionProperties);
    }

    @Test
    void shouldCreateSessionSuccessfully() {
        // Given
        List<Question> questions = TestDataFactory.createQuestionList(3);

        // When
        UUID sessionId = sessionService.createSession(questions);

        // Then
        assertThat(sessionId).isNotNull();
        verifySessionStored(sessionId, 3, 300);
    }

    @Test
    void shouldRejectNullOrEmptyQuestions() {
        assertThatThrownBy(() -> sessionService.createSession(null))
                .isInstanceOf(ResponseStatusException.class);

        assertThatThrownBy(() -> sessionService.createSession(List.of()))
                .isInstanceOf(ResponseStatusException.class);

        verify(valueOperations, never()).set(any(), any(), any());
    }

    @Test
    void shouldThrowSessionStorageExceptionOnRedisFailure() {
        // Given
        List<Question> questions = TestDataFactory.createQuestionList(2);
        doThrow(new RuntimeException("Redis failed")).when(valueOperations).set(any(), any(), any());

        // When & Then
        assertThatThrownBy(() -> sessionService.createSession(questions))
                .isInstanceOf(SessionStorageException.class)
                .hasMessage("Failed to create session");
    }

    @Test
    void shouldCheckAnswersCorrectly() {
        // Given
        List<Question> questions = TestDataFactory.createPredictableQuestions();
        Map<UUID, Integer> answers = TestDataFactory.createAnswers(false); // wrong answers
        when(valueOperations.get("quiz:session:" + TestDataFactory.TEST_SESSION_ID)).thenReturn(questions);

        // When
        List<QuestionResult> results = sessionService.checkAnswers(TestDataFactory.TEST_SESSION_ID, answers);

        // Then
        assertThat(results).hasSize(2);
        assertThat(results.get(0).correct()).isFalse();
        assertThat(results.get(1).correct()).isFalse();
    }

    @Test
    void shouldThrowSessionNotFoundWhenSessionMissing() {
        // Given
        when(valueOperations.get(anyString())).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> sessionService.checkAnswers(TestDataFactory.TEST_SESSION_ID, Map.of()))
                .isInstanceOf(SessionNotFoundException.class);
    }

    @Test
    void shouldThrowSessionStorageExceptionOnRetrieveFailure() {
        // Given
        when(valueOperations.get(anyString())).thenThrow(new RuntimeException("Redis failed"));

        // When & Then
        assertThatThrownBy(() -> sessionService.checkAnswers(TestDataFactory.TEST_SESSION_ID, Map.of()))
                .isInstanceOf(SessionStorageException.class);
    }

    @Test
    void shouldRemoveSessionGracefully() {
        // Given
        when(redisTemplate.delete(anyString())).thenReturn(true);

        // When
        sessionService.removeSession(TestDataFactory.TEST_SESSION_ID);

        // Then
        verify(redisTemplate).delete("quiz:session:" + TestDataFactory.TEST_SESSION_ID);
    }

    @Test
    void shouldHandleRemoveSessionFailureGracefully() {
        // Given
        when(redisTemplate.delete(anyString())).thenThrow(new RuntimeException("Redis failed"));

        // When - should not throw
        sessionService.removeSession(TestDataFactory.TEST_SESSION_ID);

        // Then
        verify(redisTemplate).delete(anyString());
    }

    @Test
    void shouldHandleMissingAnswers() {
        // Given
        List<Question> questions = TestDataFactory.createQuestionList(1);
        when(valueOperations.get("quiz:session:" + TestDataFactory.TEST_SESSION_ID)).thenReturn(questions);

        // When
        List<QuestionResult> results = sessionService.checkAnswers(TestDataFactory.TEST_SESSION_ID, Map.of());

        // Then
        assertThat(results).hasSize(1);
        assertThat(results.getFirst().correct()).isFalse();
        assertThat(results.getFirst().givenIndex()).isNull();
    }

    // Helper methods
    private void verifySessionStored(UUID sessionId, int questionCount, int ttlSeconds) {
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<List<Question>> questionsCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<Duration> durationCaptor = ArgumentCaptor.forClass(Duration.class);

        verify(valueOperations).set(keyCaptor.capture(), questionsCaptor.capture(), durationCaptor.capture());

        assertThat(keyCaptor.getValue()).isEqualTo("quiz:session:" + sessionId);
        assertThat(questionsCaptor.getValue()).hasSize(questionCount);
        assertThat(durationCaptor.getValue()).isEqualTo(Duration.ofSeconds(ttlSeconds));
    }
}
