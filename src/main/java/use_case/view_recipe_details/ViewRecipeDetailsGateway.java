package use_case.view_recipe_details;

import entity.Recipe;
import use_case.common.RecipeServiceException;

/**
 * Where the View Recipe Details use case gets a recipe that is not saved.
 * {@code MealDbApiGateway} provides this through {@code mealDbGateway::fetchById}
 * in {@code AppBuilder}, so the use case never depends on how recipes are fetched.
 */
public interface ViewRecipeDetailsGateway {

    /**
     * Fetches the full details of one recipe.
     *
     * @param apiId the TheMealDB id of the recipe
     * @return a new recipe with default servings and no user notes; never null
     * @throws RecipeServiceException if the service cannot be reached, returns
     *                                an error or an unexpected response, or has
     *                                no recipe with this id
     */
    Recipe fetchById(String apiId) throws RecipeServiceException;
}
