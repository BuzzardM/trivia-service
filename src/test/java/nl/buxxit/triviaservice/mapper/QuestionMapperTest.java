package nl.buxxit.triviaservice.mapper;

import nl.buxxit.triviaservice.dto.response.QuestionResponseDto;
import nl.buxxit.triviaservice.model.opentdb.OpenTdbQuestion;
import nl.buxxit.triviaservice.model.Question;
import nl.buxxit.triviaservice.testutil.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class QuestionMapperTest {

    private QuestionMapper questionMapper;

    @BeforeEach
    void setUp() {
        questionMapper = Mappers.getMapper(QuestionMapper.class);
    }

    @Test
    void shouldMapOpenTdbQuestionToQuestion() {
        // Given
        OpenTdbQuestion openTdbQuestion = TestDataFactory.createOpenTdbQuestion();

        // When
        Question result = questionMapper.toQuestion(openTdbQuestion);

        // Then
        TestDataFactory.assertQuestionStructure(result);
        assertThat(result.getQuestion()).isEqualTo("What is the capital of France?");
        assertThat(result.getCategory()).isEqualTo("Geography");
        assertThat(result.getDifficulty()).isEqualTo("easy");
        assertThat(result.getQuestionType()).isEqualTo("multiple");
        assertThat(result.getOptions()).hasSize(4);
        assertThat(result.getOptions()).containsExactlyInAnyOrder("Paris", "London", "Berlin", "Madrid");
        assertThat(result.getOptions().get(result.getCorrectOptionIndex())).isEqualTo("Paris");
    }

    @Test
    void shouldMapQuestionToResponseDto() {
        // Given
        Question question = TestDataFactory.createQuestion();

        // When
        QuestionResponseDto result = questionMapper.toQuestionResponseDto(question);

        // Then
        assertThat(result.id()).isEqualTo(question.getId());
        assertThat(result.question()).isEqualTo(question.getQuestion());
        assertThat(result.options()).isEqualTo(question.getOptions());
        assertThat(result.category()).isEqualTo(question.getCategory());
        assertThat(result.difficulty()).isEqualTo(question.getDifficulty());
    }

    @Test
    void shouldCreateShuffledOptionsWithCorrectAnswer() {
        // Given
        OpenTdbQuestion openTdbQuestion = TestDataFactory.createOpenTdbQuestion();

        // When
        Question result = questionMapper.toQuestion(openTdbQuestion);

        // Then
        assertThat(result.getOptions()).hasSize(4);
        assertThat(result.getOptions()).containsExactlyInAnyOrder("Paris", "London", "Berlin", "Madrid");
        assertThat(result.getOptions().get(result.getCorrectOptionIndex())).isEqualTo("Paris");
    }

    @Test
    void shouldFindCorrectOptionIndex() {
        // Given
        OpenTdbQuestion openTdbQuestion = TestDataFactory.createOpenTdbQuestion();

        // When
        Question result = questionMapper.toQuestion(openTdbQuestion);

        // Then
        assertThat(result.getCorrectOptionIndex()).isBetween(0, 3);
        assertThat(result.getOptions().get(result.getCorrectOptionIndex())).isEqualTo("Paris");
    }

    @Test
    void shouldHandleBooleanQuestion() {
        // Given
        OpenTdbQuestion booleanQuestion = new OpenTdbQuestion(
                "Science", "boolean", "easy", "Water freezes at 0°C", "True", List.of("False")
        );

        // When
        Question result = questionMapper.toQuestion(booleanQuestion);

        // Then
        assertThat(result.getOptions()).hasSize(2);
        assertThat(result.getOptions()).containsExactlyInAnyOrder("True", "False");
        assertThat(result.getQuestionType()).isEqualTo("boolean");
        assertThat(result.getOptions().get(result.getCorrectOptionIndex())).isEqualTo("True");
    }
}