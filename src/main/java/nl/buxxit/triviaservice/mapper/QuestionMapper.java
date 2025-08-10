package nl.buxxit.triviaservice.mapper;

import nl.buxxit.triviaservice.dto.response.QuestionResponseDto;
import nl.buxxit.triviaservice.model.opentdb.OpenTdbQuestion;
import nl.buxxit.triviaservice.model.Question;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public abstract class QuestionMapper {

    @Mapping(target = "id", expression = "java(java.util.UUID.randomUUID())")
    @Mapping(target = "options", ignore = true)
    @Mapping(target = "correctOptionIndex", ignore = true)
    @Mapping(target = "questionType", source = "type")
    public abstract Question toQuestion(OpenTdbQuestion openTdbQuestion);

    @AfterMapping
    protected void setOptionsAndIndex(OpenTdbQuestion source, @MappingTarget Question target) {
        List<String> options = new ArrayList<>(source.incorrect_answers());
        options.add(source.correct_answer());
        Collections.shuffle(options);

        target.setOptions(options);
        target.setCorrectOptionIndex(options.indexOf(source.correct_answer()));
    }

    @Mapping(target = "id", source = "id")
    @Mapping(target = "question", source = "question")
    @Mapping(target = "options", source = "options")
    @Mapping(target = "category", source = "category")
    @Mapping(target = "difficulty", source = "difficulty")
    public abstract QuestionResponseDto toQuestionResponseDto(Question question);
}