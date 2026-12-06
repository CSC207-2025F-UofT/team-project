package use_case.meal_generator.search_recipe;

import java.io.IOException;

/** Internal recipe-search service for the Generate Meal use case. */
@FunctionalInterface
public interface SearchRecipeInputBoundary {
    SearchRecipeOutputData search(SearchRecipeInputData inputData) throws IOException, InterruptedException;
}
