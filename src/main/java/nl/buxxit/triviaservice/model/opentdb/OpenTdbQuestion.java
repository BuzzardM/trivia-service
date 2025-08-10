package nl.buxxit.triviaservice.model.opentdb;

import java.util.List;

public record OpenTdbQuestion(
        String category,
        String type,
        String difficulty,
        String question,
        String correct_answer,
        List<String> incorrect_answers
) {}
