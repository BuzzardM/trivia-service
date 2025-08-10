package nl.buxxit.triviaservice.dto.request;

public record QuestionsRequestConfig(
        Integer amount,
        Integer category,
        String difficulty,
        String type
) {
}
