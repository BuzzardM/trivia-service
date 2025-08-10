package nl.buxxit.triviaservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import nl.buxxit.triviaservice.config.OpenTdbProperties;
import nl.buxxit.triviaservice.exception.exceptions.QuestionProviderException;
import nl.buxxit.triviaservice.mapper.CategoryMapper;
import nl.buxxit.triviaservice.model.Category;
import nl.buxxit.triviaservice.model.opentdb.OpenTdbCategoriesResponse;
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

@RestClientTest(CategoryService.class)
@TestPropertySource(properties = "opentdb.base-url=https://testapi.com")
@EnableConfigurationProperties(OpenTdbProperties.class)
class CategoryServiceIntegrationTest {

    @Autowired private CategoryService categoryService;
    @Autowired private MockRestServiceServer mockServer;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private CategoryMapper categoryMapper;

    @Test
    void shouldFetchCategoriesSuccessfully() throws Exception {
        // Given
        OpenTdbCategoriesResponse apiResponse = TestDataFactory.createOpenTdbCategoriesResponse(5);
        List<Category> expectedCategories = TestDataFactory.createCategoryList(5);

        setupMockMapper(apiResponse, expectedCategories);
        expectSuccessfulApiCall("https://testapi.com/api_category.php", apiResponse);

        // When
        List<Category> result = categoryService.getCategories();

        // Then
        assertThat(result).hasSize(5).isEqualTo(expectedCategories);
        mockServer.verify();
    }

    @Test
    void shouldThrowQuestionProviderExceptionWhenApiReturnsNull() throws Exception {
        // Given
        expectSuccessfulApiCall("https://testapi.com/api_category.php", null);

        // When & Then
        assertThatThrownBy(() -> categoryService.getCategories())
                .isInstanceOf(QuestionProviderException.class)
                .hasMessage("OpenTDB returned invalid categories response");

        mockServer.verify();
    }

    @Test
    void shouldThrowQuestionProviderExceptionWhenNetworkError() throws Exception {
        // Given
        mockServer.expect(requestTo("https://testapi.com/api_category.php"))
                .andRespond(withServerError());

        // When & Then
        assertThatThrownBy(() -> categoryService.getCategories())
                .isInstanceOf(QuestionProviderException.class)
                .hasMessage("Failed to fetch categories from OpenTDB");

        mockServer.verify();
    }

    // Helper methods
    private void setupMockMapper(OpenTdbCategoriesResponse apiResponse, List<Category> expectedCategories) {
        if (apiResponse != null && apiResponse.trivia_categories() != null) {
            AtomicInteger i = new AtomicInteger(0);
            when(categoryMapper.toCategory(any()))
                    .thenAnswer(inv -> expectedCategories.get(i.getAndIncrement()));
        }
    }

    private void expectSuccessfulApiCall(String url, OpenTdbCategoriesResponse response) throws Exception {
        if (response != null) {
            mockServer.expect(requestTo(url))
                    .andRespond(withSuccess(objectMapper.writeValueAsString(response), MediaType.APPLICATION_JSON));
        } else {
            mockServer.expect(requestTo(url))
                    .andRespond(withSuccess("null", MediaType.APPLICATION_JSON));
        }
    }
}
