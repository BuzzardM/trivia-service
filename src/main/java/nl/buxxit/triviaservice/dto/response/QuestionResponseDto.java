package nl.buxxit.triviaservice.dto.response;

import java.util.List;
import java.util.UUID;

public record QuestionResponseDto(
        UUID id,
        String question,
        List<String> options,
        String category,
        String difficulty
) {
}
