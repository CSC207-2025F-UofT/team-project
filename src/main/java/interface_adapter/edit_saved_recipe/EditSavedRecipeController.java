package interface_adapter.edit_saved_recipe;

import java.util.ArrayList;
import java.util.List;
import use_case.edit_saved_recipe.EditSavedRecipeInputBoundary;
import use_case.edit_saved_recipe.EditSavedRecipeInputData;
import use_case.edit_saved_recipe.IngredientData;

/**
 * The Controller for the Edit Saved Recipe use case. Turns the edit form's
 * plain values into input data and calls the input boundary.
 */
public class EditSavedRecipeController {

    private final EditSavedRecipeInputBoundary editSavedRecipeInteractor;

    /**
     * Creates the controller.
     *
     * @param editSavedRecipeInteractor the Edit Saved Recipe use case
     */
    public EditSavedRecipeController(EditSavedRecipeInputBoundary editSavedRecipeInteractor) {
        this.editSavedRecipeInteractor = editSavedRecipeInteractor;
    }

    /**
     * Executes the Edit Saved Recipe use case with the whole edit form.
     *
     * @param apiId              the TheMealDB id of the recipe to edit
     * @param notes              the new user notes
     * @param servings           the new serving count
     * @param ingredientNames    the ingredient names, in recipe order
     * @param ingredientMeasures the ingredient measures, in the same order
     * @throws IllegalArgumentException if the two ingredient lists differ in length
     */
    public void execute(String apiId, String notes, int servings,
                        List<String> ingredientNames, List<String> ingredientMeasures) {
        final List<IngredientData> rows = pairIngredients(ingredientNames, ingredientMeasures);
        final EditSavedRecipeInputData inputData =
                new EditSavedRecipeInputData(apiId, notes, servings, rows);
        editSavedRecipeInteractor.execute(inputData);
    }

    /**
     * Pairs names and measures by position into ingredient rows.
     *
     * @param names    the ingredient names, in recipe order
     * @param measures the ingredient measures, in the same order
     * @return one row per position, in order
     * @throws IllegalArgumentException if the two lists differ in length
     */
    private List<IngredientData> pairIngredients(List<String> names, List<String> measures) {
        if (names.size() != measures.size()) {
            throw new IllegalArgumentException("Got " + names.size() + " ingredient names but "
                    + measures.size() + " measures; the view must send one of each per row.");
        }
        final List<IngredientData> rows = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            rows.add(new IngredientData(names.get(i), measures.get(i)));
        }
        return rows;
    }
}
