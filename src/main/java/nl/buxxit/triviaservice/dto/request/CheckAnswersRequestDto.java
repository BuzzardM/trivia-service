package nl.buxxit.triviaservice.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.UUID;

public record CheckAnswersRequestDto(
        @NotNull UUID sessionId,
        Map<@NotNull UUID, @NotNull @Min(0) Integer> answers
) {}
