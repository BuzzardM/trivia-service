package nl.buxxit.triviaservice.dto.response;

import nl.buxxit.triviaservice.model.Category;

import java.util.List;

public record CategoriesResponseDto (List<Category> categories) {

}
