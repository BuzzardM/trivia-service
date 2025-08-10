package nl.buxxit.triviaservice.model.opentdb;

import java.util.List;

public record OpenTdbCategoriesResponse(List<OpenTdbCategory> trivia_categories) {
}
