package use_case.view_recipe_details;

import entity.Recipe;

/**
 * What the View Recipe Details use case needs from the saved-recipe
 * collection. The in-memory and SQLite recipe DAOs implement this.
 */
public interface ViewRecipeDetailsDataAccessInterface {

    /**
     * Looks up a saved recipe.
     *
     * @param apiId the TheMealDB id of the recipe
     * @return the saved recipe, or null if no recipe with this apiId is saved
     */
    Recipe getSavedRecipe(String apiId);
}
