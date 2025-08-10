package nl.buxxit.triviaservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "quiz.session")
public class SessionProperties {
    private int ttlSeconds = 7200;
}
