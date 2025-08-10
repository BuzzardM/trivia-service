package nl.buxxit.triviaservice.dto.response;

public record QuestionsResponseDto(
        java.util.UUID sessionId,
        java.util.List<QuestionResponseDto> questions
) {
}