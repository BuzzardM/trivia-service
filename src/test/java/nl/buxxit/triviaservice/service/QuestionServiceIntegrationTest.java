package nl.buxxit.triviaservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import nl.buxxit.triviaservice.config.OpenTdbProperties;
import nl.buxxit.triviaservice.dto.request.QuestionsRequestConfig;
import nl.buxxit.triviaservice.exception.exceptions.QuestionProviderException;
import nl.buxxit.triviaservice.mapper.QuestionMapper;
import nl.buxxit.triviaservice.model.opentdb.OpenTdbQuestionsResponse;
import nl.buxxit.triviaservice.model.Question;
import nl.buxxit.triviaservice.testutil.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

@RestClientTest(QuestionService.class)
@TestPropertySource(properties = "opentdb.base-url=https://testapi.com")
@TestPropertySource(properties = "opentdb.default-question-amount=5")
@EnableConfigurationProperties(OpenTdbProperties.class)
class QuestionServiceIntegrationTest {

    @Autowired private QuestionService questionService;
    @Autowired private MockRestServiceServer mockServer;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private QuestionMapper questionMapper;

    @Test
    void shouldFetchQuestionsSuccessfully() throws Exception {
        // Given
        QuestionsRequestConfig config = TestDataFactory.createRequestConfig();
        OpenTdbQuestionsResponse apiResponse = TestDataFactory.createOpenTdbResponse(2);
        List<Question> expectedQuestions = TestDataFactory.createQuestionList(2);

        setupMockMapper(apiResponse, expectedQuestions);
        expectSuccessfulApiCall("https://testapi.com/api.php?amount=10&category=9&difficulty=easy&type=multiple", apiResponse);

        // When
        List<Question> result = questionService.getQuestions(config);

        // Then
        assertThat(result).hasSize(2).isEqualTo(expectedQuestions);
        mockServer.verify();
    }

    @Test
    void shouldUseDefaultAmountWhenNotProvided() throws Exception {
        // Given
        QuestionsRequestConfig config = new QuestionsRequestConfig(null, 9, "easy", "multiple");
        OpenTdbQuestionsResponse apiResponse = TestDataFactory.createOpenTdbResponse(5);
        List<Question> expectedQuestions = TestDataFactory.createQuestionList(5);

        setupMockMapper(apiResponse, expectedQuestions);
        expectSuccessfulApiCall("https://testapi.com/api.php?amount=5&category=9&difficulty=easy&type=multiple", apiResponse);

        // When
        List<Question> result = questionService.getQuestions(config);

        // Then
        assertThat(result).hasSize(5);
        mockServer.verify();
    }

    @Test
    void shouldThrowQuestionProviderExceptionWhenApiReturnsErrorCode() throws Exception {
        // Given
        QuestionsRequestConfig config = TestDataFactory.createRequestConfig();
        OpenTdbQuestionsResponse errorResponse = TestDataFactory.createErrorResponse(1);

        expectSuccessfulApiCall("https://testapi.com/api.php?amount=10&category=9&difficulty=easy&type=multiple", errorResponse);

        // When & Then
        assertThatThrownBy(() -> questionService.getQuestions(config))
                .isInstanceOf(QuestionProviderException.class)
                .hasMessage("OpenTDB returned error code: 1");

        mockServer.verify();
    }

    @Test
    void shouldThrowQuestionProviderExceptionWhenNetworkError() throws Exception {
        // Given
        QuestionsRequestConfig config = TestDataFactory.createRequestConfig();

        mockServer.expect(requestTo("https://testapi.com/api.php?amount=10&category=9&difficulty=easy&type=multiple"))
                .andRespond(withServerError());

        // When & Then
        assertThatThrownBy(() -> questionService.getQuestions(config))
                .isInstanceOf(QuestionProviderException.class)
                .hasMessage("Failed to fetch questions from OpenTDB");

        mockServer.verify();
    }

    // Helper methods
    private void setupMockMapper(OpenTdbQuestionsResponse apiResponse, List<Question> expectedQuestions) {
        AtomicInteger i = new AtomicInteger(0);
        when(questionMapper.toQuestion(any()))
                .thenAnswer(inv -> expectedQuestions.get(i.getAndIncrement()));
    }

    private void expectSuccessfulApiCall(String url, OpenTdbQuestionsResponse response) throws Exception {
        mockServer.expect(requestTo(url))
                .andRespond(withSuccess(objectMapper.writeValueAsString(response), MediaType.APPLICATION_JSON));
    }
}
