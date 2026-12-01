package use_case.edit_saved_recipe;

import java.util.List;

/**
 * The output data for the Edit Saved Recipe use case: the recipe as it is
 * after the edit. Holds plain values, never a Recipe.
 */
public class EditSavedRecipeOutputData {

    private final String apiId;
    private final String name;
    private final int servings;
    private final String notes;
    private final List<IngredientData> ingredients;

    /**
     * Creates the output data for an edited recipe.
     *
     * @param apiId       the TheMealDB id of the recipe
     * @param name        the recipe name
     * @param servings    the serving count after the edit
     * @param notes       the user notes after the edit
     * @param ingredients the ingredient rows after the edit, in order
     */
    public EditSavedRecipeOutputData(String apiId, String name, int servings, String notes,
                                     List<IngredientData> ingredients) {
        this.apiId = apiId;
        this.name = name;
        this.servings = servings;
        this.notes = notes;
        this.ingredients = List.copyOf(ingredients);
    }

    /**
     * Returns the TheMealDB id of the recipe.
     *
     * @return the recipe's apiId
     */
    public String getApiId() {
        return apiId;
    }

    /**
     * Returns the recipe name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the serving count after the edit.
     *
     * @return the servings
     */
    public int getServings() {
        return servings;
    }

    /**
     * Returns the user notes after the edit.
     *
     * @return the notes
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Returns the ingredient rows after the edit, in order.
     *
     * @return a read-only list of ingredient rows
     */
    public List<IngredientData> getIngredients() {
        return ingredients;
    }
}
