package nl.buxxit.triviaservice.service;

import lombok.RequiredArgsConstructor;
import nl.buxxit.triviaservice.dto.request.QuestionsRequestConfig;
import nl.buxxit.triviaservice.model.Category;
import nl.buxxit.triviaservice.model.Question;
import nl.buxxit.triviaservice.model.QuestionResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QuizService {
    private final QuestionService questionService;
    private final SessionService sessionService;
    private final CategoryService categoryService;

    public List<Question> getQuestions(QuestionsRequestConfig config) {
        return questionService.getQuestions(config);
    }

    public UUID createSession(List<Question> questions) {
        return sessionService.createSession(questions);
    }

    public List<QuestionResult> checkAnswers(UUID sessionId, Map<UUID, Integer> answers) {
        List<QuestionResult> results = sessionService.checkAnswers(sessionId, answers);
        sessionService.removeSession(sessionId);
        return results;
    }

    public List<Category> getCategories() {
        return categoryService.getCategories();
    }
}