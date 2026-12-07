package use_case.meal_generator.generate_meal.recipe_search;

import java.io.IOException;

/** Internal recipe-search service for the Generate Meal use case. */
@FunctionalInterface
public interface RecipeSearchInterface {
    RecipeSearchOutputData search(RecipeSearchInputData inputData) throws IOException, InterruptedException;
}
