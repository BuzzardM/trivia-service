package nl.buxxit.triviaservice.mapper;

import nl.buxxit.triviaservice.dto.request.QuestionsRequestConfig;
import nl.buxxit.triviaservice.dto.request.QuestionsRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface QuizRequestMapper {
    QuestionsRequestConfig toConfig(QuestionsRequestDto dto);
}
