package nl.buxxit.triviaservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import nl.buxxit.triviaservice.dto.request.CheckAnswersRequestDto;
import nl.buxxit.triviaservice.dto.response.CategoriesResponseDto;
import nl.buxxit.triviaservice.dto.response.CheckAnswersResponseDto;
import nl.buxxit.triviaservice.dto.response.QuestionsResponseDto;
import nl.buxxit.triviaservice.model.Category;
import nl.buxxit.triviaservice.model.Question;
import nl.buxxit.triviaservice.model.QuestionResult;
import nl.buxxit.triviaservice.service.QuizService;
import nl.buxxit.triviaservice.testutil.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class QuizControllerIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private QuizService quizService;

    @Test
    void shouldGetQuestionsSuccessfully() throws Exception {
        // Given
        List<Question> questions = TestDataFactory.createQuestionList(3);
        when(quizService.getQuestions(any())).thenReturn(questions);
        when(quizService.createSession(questions)).thenReturn(TestDataFactory.TEST_SESSION_ID);

        // When & Then
        MvcResult result = mockMvc.perform(get("/v1/quiz/questions")
                        .param("amount", "3")
                        .param("category", "9")
                        .param("difficulty", "easy")
                        .param("type", "multiple"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.sessionId").value(TestDataFactory.TEST_SESSION_ID.toString()))
                .andExpect(jsonPath("$.questions").isArray())
                .andExpect(jsonPath("$.questions.length()").value(3))
                .andReturn();

        QuestionsResponseDto response = parseResponse(result, QuestionsResponseDto.class);
        assertThat(response.sessionId()).isEqualTo(TestDataFactory.TEST_SESSION_ID);
        assertThat(response.questions()).hasSize(3);
        response.questions().forEach(TestDataFactory::assertQuestionResponseStructure);
    }

    @Test
    void shouldGetQuestionsWithMinimalParameters() throws Exception {
        // Given
        List<Question> questions = TestDataFactory.createQuestionList(1);
        when(quizService.getQuestions(any())).thenReturn(questions);
        when(quizService.createSession(questions)).thenReturn(TestDataFactory.TEST_SESSION_ID);

        // When & Then
        mockMvc.perform(get("/v1/quiz/questions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").exists())
                .andExpect(jsonPath("$.questions").isArray());
    }

    @Test
    void shouldCheckAnswersSuccessfully() throws Exception {
        // Given
        Map<UUID, Integer> answers = TestDataFactory.createAnswers(true);
        List<QuestionResult> results = List.of(
                TestDataFactory.createResult(TestDataFactory.TEST_QUESTION_ID_1, true, 2, 2),
                TestDataFactory.createResult(TestDataFactory.TEST_QUESTION_ID_2, true, 2, 2)
        );

        CheckAnswersRequestDto request = TestDataFactory.createCheckAnswersRequest(TestDataFactory.TEST_SESSION_ID, answers);
        when(quizService.checkAnswers(TestDataFactory.TEST_SESSION_ID, answers)).thenReturn(results);

        // When & Then
        MvcResult result = mockMvc.perform(post("/v1/quiz/check-answers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.sessionId").value(TestDataFactory.TEST_SESSION_ID.toString()))
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.correct").value(2))
                .andReturn();

        CheckAnswersResponseDto response = parseResponse(result, CheckAnswersResponseDto.class);
        assertThat(response.total()).isEqualTo(2);
        assertThat(response.correct()).isEqualTo(2);
        assertThat(response.details()).hasSize(2);
    }

    @Test
    void shouldHandleEmptyAnswers() throws Exception {
        // Given
        CheckAnswersRequestDto request = TestDataFactory.createCheckAnswersRequest(TestDataFactory.TEST_SESSION_ID, Map.of());
        when(quizService.checkAnswers(TestDataFactory.TEST_SESSION_ID, Map.of())).thenReturn(List.of());

        // When & Then
        mockMvc.perform(post("/v1/quiz/check-answers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.correct").value(0));
    }

    @Test
    void shouldRejectInvalidRequests() throws Exception {
        // Invalid JSON
        mockMvc.perform(post("/v1/quiz/check-answers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("invalid json"))
                .andExpect(status().isBadRequest());

        // Missing sessionId
        mockMvc.perform(post("/v1/quiz/check-answers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answers\": {}}"))
                .andExpect(status().isBadRequest());

        // Negative amount
        mockMvc.perform(get("/v1/quiz/questions").param("amount", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetCategoriesSuccessfully() throws Exception {
        // Given
        List<Category> categories = TestDataFactory.createCategoryList(3);
        when(quizService.getCategories()).thenReturn(categories);

        // When & Then
        MvcResult result = mockMvc.perform(get("/v1/quiz/categories"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.categories").isArray())
                .andExpect(jsonPath("$.categories.length()").value(3))
                .andExpect(jsonPath("$.categories[0].id").exists())
                .andExpect(jsonPath("$.categories[0].name").exists())
                .andReturn();

        CategoriesResponseDto response = parseResponse(result, CategoriesResponseDto.class);
        assertThat(response.categories()).hasSize(3);
        response.categories().forEach(TestDataFactory::assertCategoryStructure);
    }

    // Helper method
    private <T> T parseResponse(MvcResult result, Class<T> responseType) throws Exception {
        String responseBody = result.getResponse().getContentAsString();
        return objectMapper.readValue(responseBody, responseType);
    }
}