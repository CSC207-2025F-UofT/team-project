package use_case.undo_edit;

import entity.Ingredient;
import entity.Recipe;

import java.util.ArrayList;
import java.util.List;

/**
 * Undoes the last edit to a saved recipe: takes the latest snapshot from the
 * caretaker, has the recipe restore itself from it, and saves the recipe.
 */
public class UndoEditInteractor implements UndoEditInputBoundary {
    static final String NOT_SAVED_MESSAGE = "This recipe is not in your collection.";
    static final String NOTHING_TO_UNDO_MESSAGE = "There is nothing to undo.";

    private final UndoEditDataAccessInterface recipeDataAccess;
    private final RecipeSnapshotHistory history;
    private final UndoEditOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param recipeDataAccess the user's saved-recipe collection
     * @param history          the snapshots taken before each edit
     * @param presenter        receives the result
     */
    public UndoEditInteractor(UndoEditDataAccessInterface recipeDataAccess,
                              RecipeSnapshotHistory history,
                              UndoEditOutputBoundary presenter) {
        this.recipeDataAccess = recipeDataAccess;
        this.history = history;
        this.presenter = presenter;
    }

    @Override
    public void execute(UndoEditInputData inputData) {
        String apiId = inputData.getApiId();
        Recipe recipe = recipeDataAccess.getSavedRecipe(apiId);
        if (recipe == null) {
            presenter.prepareFailView(NOT_SAVED_MESSAGE);
            return;
        }
        Recipe.Memento snapshot = history.takeLatest(apiId);
        if (snapshot == null) {
            presenter.prepareFailView(NOTHING_TO_UNDO_MESSAGE);
            return;
        }
        recipe.restore(snapshot);
        recipeDataAccess.save(recipe);
        presenter.prepareSuccessView(toOutputData(recipe));
    }

    private static UndoEditOutputData toOutputData(Recipe recipe) {
        List<String> names = new ArrayList<>();
        List<String> measures = new ArrayList<>();
        for (Ingredient ingredient : recipe.getIngredients()) {
            names.add(ingredient.getName());
            measures.add(ingredient.getMeasure());
        }
        return new UndoEditOutputData(recipe.getApiId(), recipe.getName(),
                recipe.getServings(), recipe.getUserNotes(), names, measures);
    }
}
