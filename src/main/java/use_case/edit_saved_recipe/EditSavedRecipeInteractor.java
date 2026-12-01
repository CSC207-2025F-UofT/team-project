package use_case.edit_saved_recipe;

import entity.Ingredient;
import entity.Recipe;
import java.util.ArrayList;
import java.util.List;

/**
 * The interactor for the Edit Saved Recipe use case. Checks the whole edit form
 * first, then applies the notes, servings and ingredient swaps through
 * Recipe's own methods and saves the recipe. A rejected edit changes nothing.
 */
public class EditSavedRecipeInteractor implements EditSavedRecipeInputBoundary {

    static final String NOT_SAVED_MESSAGE = "This recipe is not in your collection.";
    static final String INVALID_SERVINGS_MESSAGE = "Servings must be at least 1.";
    static final String INGREDIENT_COUNT_MESSAGE =
            "The ingredient list does not match this recipe.";
    static final String BLANK_INGREDIENT_MESSAGE = "Every ingredient needs a name.";

    private final EditSavedRecipeDataAccessInterface recipeDataAccess;
    private final EditSavedRecipeOutputBoundary presenter;
    private final RecipeSnapshotRecorder snapshotRecorder;

    /**
     * Creates the interactor without undo history: edits are not recorded.
     *
     * @param recipeDataAccess the user's saved-recipe collection
     * @param presenter        receives the success or fail result
     */
    public EditSavedRecipeInteractor(EditSavedRecipeDataAccessInterface recipeDataAccess,
                                     EditSavedRecipeOutputBoundary presenter) {
        this(recipeDataAccess, presenter, (apiId, snapshot) -> { });
    }

    /**
     * Creates the interactor that records a snapshot of the recipe before each
     * successful edit, so Undo Edit can put it back.
     *
     * @param recipeDataAccess the user's saved-recipe collection
     * @param presenter        receives the success or fail result
     * @param snapshotRecorder where the snapshot taken before each edit is kept
     */
    public EditSavedRecipeInteractor(EditSavedRecipeDataAccessInterface recipeDataAccess,
                                     EditSavedRecipeOutputBoundary presenter,
                                     RecipeSnapshotRecorder snapshotRecorder) {
        this.recipeDataAccess = recipeDataAccess;
        this.presenter = presenter;
        this.snapshotRecorder = snapshotRecorder;
    }

    /**
     * Applies the edit form to the saved recipe unless any part of it is invalid.
     *
     * @param inputData the edit form
     */
    @Override
    public void execute(EditSavedRecipeInputData inputData) {
        Recipe recipe = recipeDataAccess.getSavedRecipe(inputData.getApiId());
        if (recipe == null) {
            presenter.prepareFailView(NOT_SAVED_MESSAGE);
            return;
        }
        if (inputData.getServings() < 1) {
            presenter.prepareFailView(INVALID_SERVINGS_MESSAGE);
            return;
        }
        if (inputData.getIngredients().size() != recipe.getIngredients().size()) {
            presenter.prepareFailView(INGREDIENT_COUNT_MESSAGE);
            return;
        }
        if (hasBlankName(inputData.getIngredients())) {
            presenter.prepareFailView(BLANK_INGREDIENT_MESSAGE);
            return;
        }
        List<Ingredient> newIngredients = buildIngredients(inputData.getIngredients());
        // Every check passed: keep the recipe's current state so this edit can be undone.
        snapshotRecorder.record(recipe.getApiId(), recipe.createMemento());
        applyChanges(recipe, inputData, newIngredients);
        applyChanges(recipe, inputData, newIngredients);
        recipeDataAccess.save(recipe);
        presenter.prepareSuccessView(buildOutputData(recipe));
    }

    /**
     * Checks whether any ingredient row has a null or blank name. Uses the same
     * rule as {@link Ingredient}'s constructor, so rows that pass this check
     * always build.
     *
     * @param rows the ingredient rows from the form
     * @return true if at least one row has no name
     */
    private boolean hasBlankName(List<IngredientData> rows) {
        for (IngredientData row : rows) {
            String name = row.getName();
            if (name == null || name.isBlank()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Turns the form's ingredient rows into Ingredient entities, in order. Call
     * only after {@link #hasBlankName(List)} returns false.
     *
     * @param rows the ingredient rows from the form
     * @return the new ingredients, same order and count as the rows
     */
    private List<Ingredient> buildIngredients(List<IngredientData> rows) {
        List<Ingredient> ingredients = new ArrayList<>();
        for (IngredientData row : rows) {
            ingredients.add(new Ingredient(row.getName(), row.getMeasure()));
        }
        return ingredients;
    }

    /**
     * Changes the recipe through its own methods. Call only after every check
     * has passed, so a rejected edit never leaves the recipe half changed.
     *
     * @param recipe         the saved recipe to change
     * @param inputData      the edit form
     * @param newIngredients the ingredients built from the form, in order
     */
    private void applyChanges(Recipe recipe, EditSavedRecipeInputData inputData,
                              List<Ingredient> newIngredients) {
        recipe.updateNotes(inputData.getNotes());
        recipe.setServings(inputData.getServings());
        for (int i = 0; i < newIngredients.size(); i++) {
            recipe.replaceIngredientAt(i, newIngredients.get(i));
        }
    }

    /**
     * Copies the edited recipe into plain output values.
     *
     * @param recipe the edited recipe
     * @return the output data for the presenter
     */
    private EditSavedRecipeOutputData buildOutputData(Recipe recipe) {
        List<IngredientData> rows = new ArrayList<>();
        for (Ingredient ingredient : recipe.getIngredients()) {
            rows.add(new IngredientData(ingredient.getName(), ingredient.getMeasure()));
        }
        return new EditSavedRecipeOutputData(recipe.getApiId(), recipe.getName(),
                recipe.getServings(), recipe.getUserNotes(), rows);
    }
}
