package nl.buxxit.triviaservice.service;

import nl.buxxit.triviaservice.config.OpenTdbProperties;
import nl.buxxit.triviaservice.exception.exceptions.QuestionProviderException;
import nl.buxxit.triviaservice.mapper.CategoryMapper;
import nl.buxxit.triviaservice.model.Category;
import nl.buxxit.triviaservice.model.opentdb.OpenTdbCategoriesResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Service
public class CategoryService {
    private final RestClient restClient;
    private final CategoryMapper categoryMapper;

    public CategoryService(RestClient.Builder builder,
                           CategoryMapper categoryMapper,
                           OpenTdbProperties openTdbProperties) {
        this.categoryMapper = categoryMapper;
        this.restClient = builder
                .baseUrl(openTdbProperties.getBaseUrl())
                .build();
    }

    public List<Category> getCategories() {
        try {
            OpenTdbCategoriesResponse response = restClient.get()
                    .uri("/api_category.php")
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(OpenTdbCategoriesResponse.class);

            if (response == null || response.trivia_categories() == null) {
                throw new QuestionProviderException("OpenTDB returned invalid categories response");
            }

            return response.trivia_categories().stream()
                    .map(categoryMapper::toCategory)
                    .toList();

        } catch (RestClientException ex) {
            throw new QuestionProviderException("Failed to fetch categories from OpenTDB", ex);
        }
    }
}