package nl.buxxit.triviaservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nl.buxxit.triviaservice.dto.request.CheckAnswersRequestDto;
import nl.buxxit.triviaservice.dto.request.QuestionsRequestConfig;
import nl.buxxit.triviaservice.dto.request.QuestionsRequestDto;
import nl.buxxit.triviaservice.dto.response.CategoriesResponseDto;
import nl.buxxit.triviaservice.dto.response.CheckAnswersResponseDto;
import nl.buxxit.triviaservice.dto.response.QuestionsResponseDto;
import nl.buxxit.triviaservice.mapper.QuizRequestMapper;
import nl.buxxit.triviaservice.mapper.QuizResponseMapper;
import nl.buxxit.triviaservice.model.Category;
import nl.buxxit.triviaservice.model.Question;
import nl.buxxit.triviaservice.model.QuestionResult;
import nl.buxxit.triviaservice.service.QuizService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/quiz")
public class QuizController {
    private final QuizService quizService;
    private final QuizResponseMapper responseMapper;
    private final QuizRequestMapper requestMapper;

    @GetMapping("/questions")
    public ResponseEntity<QuestionsResponseDto> getQuestions(@Valid QuestionsRequestDto request) {
        QuestionsRequestConfig config = requestMapper.toConfig(request);
        List<Question> questions = quizService.getQuestions(config);
        UUID sessionId = quizService.createSession(questions);
        QuestionsResponseDto response = responseMapper.toQuestionsResponseDto(sessionId, questions);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/check-answers")
    public ResponseEntity<CheckAnswersResponseDto> checkAnswers(@Valid @RequestBody CheckAnswersRequestDto request) {
        List<QuestionResult> results = quizService.checkAnswers(request.sessionId(), request.answers());
        CheckAnswersResponseDto response = responseMapper.toCheckAnswersResponseDto(request.sessionId(), results);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/categories")
    public ResponseEntity<CategoriesResponseDto> getCategories() {
        List<Category> categories = quizService.getCategories();
        CategoriesResponseDto response = responseMapper.toCategoriesResponseDto(categories);

        return ResponseEntity.ok(response);
    }
}