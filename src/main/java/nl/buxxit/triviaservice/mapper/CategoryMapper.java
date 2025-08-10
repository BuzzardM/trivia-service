package nl.buxxit.triviaservice.mapper;

import nl.buxxit.triviaservice.model.Category;
import nl.buxxit.triviaservice.model.opentdb.OpenTdbCategory;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CategoryMapper {
    Category toCategory(OpenTdbCategory openTdbCategory);
}