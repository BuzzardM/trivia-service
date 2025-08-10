package nl.buxxit.triviaservice.model.opentdb;

public record OpenTdbQuestionsResponse(
        int response_code,
        java.util.List<OpenTdbQuestion> results
) {
}
