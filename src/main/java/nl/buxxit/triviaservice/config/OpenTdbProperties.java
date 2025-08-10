package nl.buxxit.triviaservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Data
@ConfigurationProperties(prefix = "opentdb")
public class OpenTdbProperties {
    private int defaultQuestionAmount = 10;
    private String baseUrl;
}