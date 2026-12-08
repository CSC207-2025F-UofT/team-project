package use_case.meal_generator.generate_meal.recipe_search;

import java.io.IOException;

/** Internal recipe-search service for the Generate Meal use case. */
@FunctionalInterface
public interface RecipeSearchInterface {
    /**
     * Searches for recipes based on the selected ingredients and calorie target.
     *
     * @param inputData the recipe search request
     * @return the recipe search results
     * @throws IOException if an I/O error prevents the search from completing
     * @throws InterruptedException if the search is interrupted
     */
    RecipeSearchOutputData search(RecipeSearchInputData inputData) throws IOException, InterruptedException;
}
