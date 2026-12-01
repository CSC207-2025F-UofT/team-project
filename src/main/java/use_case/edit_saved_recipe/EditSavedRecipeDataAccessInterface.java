package use_case.edit_saved_recipe;

import entity.Recipe;

/**
 * What the Edit Saved Recipe use case needs from the saved-recipe collection.
 * The in-memory and SQLite recipe DAOs implement this.
 */
public interface EditSavedRecipeDataAccessInterface {

    /**
     * Looks up a saved recipe.
     *
     * @param apiId the TheMealDB id of the recipe
     * @return the saved recipe, or null if no recipe with this apiId is saved
     */
    Recipe getSavedRecipe(String apiId);

    /**
     * Stores the recipe, replacing the saved one with the same apiId.
     *
     * @param recipe the edited recipe
     */
    void save(Recipe recipe);
}
