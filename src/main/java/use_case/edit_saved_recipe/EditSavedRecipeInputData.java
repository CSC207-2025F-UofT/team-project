package use_case.edit_saved_recipe;

import java.util.List;

/**
 * The input data for the Edit Saved Recipe use case: the whole edit form.
 * The ingredient list has the same order and count as the saved recipe.
 */
public class EditSavedRecipeInputData {

    private final String apiId;
    private final String notes;
    private final int servings;
    private final List<IngredientData> ingredients;

    /**
     * Creates the input data for one edit.
     *
     * @param apiId       the TheMealDB id of the recipe to edit
     * @param notes       the new user notes
     * @param servings    the new serving count
     * @param ingredients every ingredient row, in the recipe's order
     */
    public EditSavedRecipeInputData(String apiId, String notes, int servings,
                                    List<IngredientData> ingredients) {
        this.apiId = apiId;
        this.notes = notes;
        this.servings = servings;
        this.ingredients = List.copyOf(ingredients);
    }

    /**
     * Returns the TheMealDB id of the recipe to edit.
     *
     * @return the recipe's apiId
     */
    public String getApiId() {
        return apiId;
    }

    /**
     * Returns the new user notes.
     *
     * @return the notes
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Returns the new serving count.
     *
     * @return the servings
     */
    public int getServings() {
        return servings;
    }

    /**
     * Returns every ingredient row, in the recipe's order.
     *
     * @return a read-only list of ingredient rows
     */
    public List<IngredientData> getIngredients() {
        return ingredients;
    }
}
