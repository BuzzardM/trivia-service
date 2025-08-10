package nl.buxxit.triviaservice.mapper;

import nl.buxxit.triviaservice.dto.response.CategoriesResponseDto;
import nl.buxxit.triviaservice.dto.response.CheckAnswersResponseDto;
import nl.buxxit.triviaservice.dto.response.QuestionsResponseDto;
import nl.buxxit.triviaservice.model.Category;
import nl.buxxit.triviaservice.model.Question;
import nl.buxxit.triviaservice.model.QuestionResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = QuestionMapper.class)
public interface QuizResponseMapper {

    @Mapping(target = "sessionId", source = "sessionId")
    @Mapping(target = "questions", source = "questions")
    QuestionsResponseDto toQuestionsResponseDto(UUID sessionId, List<Question> questions);

    @Mapping(target = "sessionId", source = "sessionId")
    @Mapping(target = "total", expression = "java(results.size())")
    @Mapping(target = "correct", expression = "java((int) results.stream().filter(nl.buxxit.triviaservice.model.QuestionResult::correct).count())")
    @Mapping(target = "details", source = "results")
    CheckAnswersResponseDto toCheckAnswersResponseDto(UUID sessionId, List<QuestionResult> results);

    default CategoriesResponseDto toCategoriesResponseDto(List<Category> categories) {
        return new CategoriesResponseDto(categories);
    }
}