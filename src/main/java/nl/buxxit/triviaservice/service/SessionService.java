package nl.buxxit.triviaservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nl.buxxit.triviaservice.config.SessionProperties;
import nl.buxxit.triviaservice.exception.exceptions.SessionNotFoundException;
import nl.buxxit.triviaservice.exception.exceptions.SessionStorageException;
import nl.buxxit.triviaservice.model.Question;
import nl.buxxit.triviaservice.model.QuestionResult;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessionService {
    private final RedisTemplate<String, List<Question>> redisTemplate;
    private final SessionProperties sessionProperties;

    public UUID createSession(List<Question> questions) {
        if (questions == null || questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No questions to store");
        }

        UUID sessionId = UUID.randomUUID();
        String sessionKey = getSessionKey(sessionId);

        try {
            redisTemplate.opsForValue().set(
                    sessionKey,
                    new ArrayList<>(questions),
                    Duration.ofSeconds(sessionProperties.getTtlSeconds())
            );
            log.debug("Created session {} with {} questions, TTL: {}s",
                    sessionId, questions.size(), sessionProperties.getTtlSeconds());

        } catch (Exception ex) {
            log.error("Failed to store session {} in Redis", sessionId, ex);
            throw new SessionStorageException("Failed to create session", ex);
        }

        return sessionId;
    }

    public List<QuestionResult> checkAnswers(UUID sessionId, Map<UUID, Integer> givenAnswers) {
        String sessionKey = getSessionKey(sessionId);

        List<Question> questions;
        try {
            questions = redisTemplate.opsForValue().get(sessionKey);
        } catch (Exception ex) {
            log.error("Failed to retrieve session {} from Redis", sessionId, ex);
            throw new SessionStorageException("Failed to retrieve session", ex);
        }

        if (questions == null) {
            throw new SessionNotFoundException(sessionId.toString());
        }

        List<QuestionResult> results = new ArrayList<>(questions.size());
        for (Question question : questions) {
            Integer givenAnswerIndex = givenAnswers.get(question.getId());
            boolean isCorrect = givenAnswerIndex != null && question.getCorrectOptionIndex() == givenAnswerIndex;
            results.add(new QuestionResult(
                    question.getId(),
                    isCorrect,
                    question.getCorrectOptionIndex(),
                    givenAnswerIndex
            ));
        }

        log.debug("Checked answers for session {}, {} questions", sessionId, questions.size());
        return results;
    }

    public void removeSession(UUID sessionId) {
        String sessionKey = getSessionKey(sessionId);

        try {
            Boolean deleted = redisTemplate.delete(sessionKey);
            log.debug("Removed session {}, existed: {}", sessionId, deleted);
        } catch (Exception ex) {
            log.warn("Failed to remove session {} from Redis - continuing anyway", sessionId, ex);
        }
    }

    private String getSessionKey(UUID sessionId) {
        return "quiz:session:" + sessionId;
    }
}