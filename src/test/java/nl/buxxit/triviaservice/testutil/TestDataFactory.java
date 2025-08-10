package nl.buxxit.triviaservice.testutil;

import nl.buxxit.triviaservice.dto.request.CheckAnswersRequestDto;
import nl.buxxit.triviaservice.dto.request.QuestionsRequestConfig;
import nl.buxxit.triviaservice.model.*;
import nl.buxxit.triviaservice.model.opentdb.OpenTdbCategoriesResponse;
import nl.buxxit.triviaservice.model.opentdb.OpenTdbCategory;
import nl.buxxit.triviaservice.model.opentdb.OpenTdbQuestion;
import nl.buxxit.triviaservice.model.opentdb.OpenTdbQuestionsResponse;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Centralized test data factory for DRY test creation
 */
public class TestDataFactory {

    // Predictable test IDs
    public static final UUID TEST_SESSION_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    public static final UUID TEST_QUESTION_ID_1 = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");
    public static final UUID TEST_QUESTION_ID_2 = UUID.fromString("550e8400-e29b-41d4-a716-446655440002");

    // Question creation
    public static Question createQuestion() {
        return createQuestion(UUID.randomUUID());
    }

    public static Question createQuestion(UUID id) {
        return new Question(
                id,
                "What is the capital of France?",
                List.of("London", "Berlin", "Paris", "Madrid"),
                2, // Paris is correct
                "easy",
                "multiple",
                "Geography"
        );
    }

    public static List<Question> createQuestionList(int size) {
        return IntStream.range(0, size)
                .mapToObj(i -> createQuestion())
                .toList();
    }

    public static List<Question> createPredictableQuestions() {
        return List.of(
                createQuestion(TEST_QUESTION_ID_1),
                createQuestion(TEST_QUESTION_ID_2)
        );
    }

    // OpenTDB data creation
    public static OpenTdbQuestion createOpenTdbQuestion() {
        return new OpenTdbQuestion(
                "Geography",
                "multiple",
                "easy",
                "What is the capital of France?",
                "Paris",
                List.of("London", "Berlin", "Madrid")
        );
    }

    public static OpenTdbQuestionsResponse createOpenTdbResponse(int questionCount) {
        List<OpenTdbQuestion> questions = IntStream.range(0, questionCount)
                .mapToObj(i -> createOpenTdbQuestion())
                .toList();
        return new OpenTdbQuestionsResponse(0, questions);
    }

    public static OpenTdbQuestionsResponse createErrorResponse(int errorCode) {
        return new OpenTdbQuestionsResponse(errorCode, List.of());
    }

    // Request/Response creation
    public static QuestionsRequestConfig createRequestConfig() {
        return new QuestionsRequestConfig(10, 9, "easy", "multiple");
    }

    public static CheckAnswersRequestDto createCheckAnswersRequest(UUID sessionId, Map<UUID, Integer> answers) {
        return new CheckAnswersRequestDto(sessionId, answers);
    }

    public static Map<UUID, Integer> createAnswers(boolean allCorrect) {
        return Map.of(
                TEST_QUESTION_ID_1, allCorrect ? 2 : 1, // 2 is correct
                TEST_QUESTION_ID_2, allCorrect ? 2 : 0  // 2 is correct
        );
    }

    public static QuestionResult createResult(UUID questionId, boolean correct, int correctIndex, Integer givenIndex) {
        return new QuestionResult(questionId, correct, correctIndex, givenIndex);
    }

    public static Category createCategory(Integer id, String name) {
        return new Category(id, name);
    }

    public static List<Category> createCategoryList(int size) {
        return IntStream.range(0, size)
                .mapToObj(i -> createCategory(9 + i, "Category " + (i + 1)))
                .toList();
    }

    public static OpenTdbCategoriesResponse createOpenTdbCategoriesResponse(int categoryCount) {
        List<OpenTdbCategory> categories = IntStream.range(0, categoryCount)
                .mapToObj(i -> new OpenTdbCategory(9 + i, "Category " + (i + 1)))
                .toList();
        return new OpenTdbCategoriesResponse(categories);
    }

    // Common assertions
    public static void assertQuestionStructure(Question question) {
        assertThat(question.getId()).isNotNull();
        assertThat(question.getQuestion()).isNotBlank();
        assertThat(question.getOptions()).isNotEmpty();
        assertThat(question.getCorrectOptionIndex()).isBetween(0, question.getOptions().size() - 1);
    }

    public static void assertQuestionResponseStructure(nl.buxxit.triviaservice.dto.response.QuestionResponseDto questionDto) {
        assertThat(questionDto.id()).isNotNull();
        assertThat(questionDto.question()).isNotBlank();
        assertThat(questionDto.options()).isNotEmpty();
        assertThat(questionDto.category()).isNotBlank();
        assertThat(questionDto.difficulty()).isNotBlank();
    }

    public static void assertErrorResponse(Map<String, Object> body, String expectedError, String expectedMessage) {
        assertThat(body.get("error")).isEqualTo(expectedError);
        assertThat(body.get("message")).isEqualTo(expectedMessage);
        assertThat(body.get("timestamp")).isInstanceOf(LocalDateTime.class);
        assertThat((LocalDateTime) body.get("timestamp")).isAfter(LocalDateTime.now().minusMinutes(1));
    }

    public static void assertCategoryStructure(Category category) {
        assertThat(category.id()).isNotNull();
        assertThat(category.name()).isNotBlank();
    }
}