package nl.buxxit.triviaservice.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

public record QuestionsRequestDto(
        @Min(value = 1, message = "Amount must be at least 1")
        @Max(value = 50, message = "Amount cannot exceed 50")
        Integer amount,

        @Min(value = 1, message = "Category must be a positive number")
        Integer category,

        @Pattern(regexp = "^(easy|medium|hard)$", message = "Difficulty must be 'easy', 'medium', or 'hard'")
        String difficulty,

        @Pattern(regexp = "^(multiple|boolean)$", message = "Type must be 'multiple' or 'boolean'")
        String type
) {
}