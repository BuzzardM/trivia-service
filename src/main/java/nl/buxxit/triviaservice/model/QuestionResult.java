package nl.buxxit.triviaservice.model;

import java.util.UUID;

public record QuestionResult(
        UUID questionId,
        boolean correct,
        int correctIndex,
        Integer givenIndex
) {}
