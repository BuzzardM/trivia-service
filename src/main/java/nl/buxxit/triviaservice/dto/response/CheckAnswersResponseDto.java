package nl.buxxit.triviaservice.dto.response;

import nl.buxxit.triviaservice.model.QuestionResult;

import java.util.List;
import java.util.UUID;

public record CheckAnswersResponseDto(
        UUID sessionId,
        int total,
        int correct,
        List<QuestionResult> details
) {
}
