package nl.buxxit.triviaservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Question {
    private UUID id;
    private String question;
    private List<String> options;
    private int correctOptionIndex;
    private String difficulty;
    private String questionType;
    private String category;
}