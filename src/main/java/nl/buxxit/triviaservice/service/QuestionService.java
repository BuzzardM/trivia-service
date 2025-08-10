package nl.buxxit.triviaservice.service;

import nl.buxxit.triviaservice.config.OpenTdbProperties;
import nl.buxxit.triviaservice.dto.request.QuestionsRequestConfig;
import nl.buxxit.triviaservice.exception.exceptions.QuestionProviderException;
import nl.buxxit.triviaservice.mapper.QuestionMapper;
import nl.buxxit.triviaservice.model.opentdb.OpenTdbQuestionsResponse;
import nl.buxxit.triviaservice.model.Question;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Service
public class QuestionService {
    private final RestClient restClient;
    private final QuestionMapper questionMapper;
    private final OpenTdbProperties openTdbProperties;

    public QuestionService(RestClient.Builder builder,
                           QuestionMapper questionMapper,
                           OpenTdbProperties openTdbProperties) {
        this.questionMapper = questionMapper;
        this.openTdbProperties = openTdbProperties;
        this.restClient = builder
                .baseUrl(openTdbProperties.getBaseUrl())
                .build();
    }

    public List<Question> getQuestions(QuestionsRequestConfig config) {
        URI requestUri = buildUri(config);

        try {
            OpenTdbQuestionsResponse response = restClient.get()
                    .uri(requestUri)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(OpenTdbQuestionsResponse.class);

            if (response == null || response.response_code() != 0) {
                throw new QuestionProviderException("OpenTDB returned error code: " +
                        (response != null ? response.response_code() : "null response"));
            }

            return response.results().stream()
                    .map(questionMapper::toQuestion)
                    .toList();

        } catch (RestClientException ex) {
            throw new QuestionProviderException("Failed to fetch questions from OpenTDB", ex);
        }
    }

    private URI buildUri(QuestionsRequestConfig config) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString("/api.php");

        // use provided value or default
        int amount = config.amount() != null ? config.amount() : openTdbProperties.getDefaultQuestionAmount();
        builder.queryParam("amount", amount);

        if (config.category() != null) {
            builder.queryParam("category", config.category());
        }
        if (config.difficulty() != null) {
            builder.queryParam("difficulty", config.difficulty());
        }
        if (config.type() != null) {
            builder.queryParam("type", config.type());
        }

        return builder.build().toUri();
    }
}