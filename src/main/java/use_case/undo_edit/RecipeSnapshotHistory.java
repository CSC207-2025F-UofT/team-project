package use_case.undo_edit;

import entity.Recipe;

/**
 * Where Undo Edit gets the snapshot to go back to. The caretaker in the Memento
 * pattern implements this; it can store snapshots but cannot read them.
 */
public interface RecipeSnapshotHistory {

    /**
     * Removes and returns the most recent snapshot of a recipe.
     *
     * @param apiId the TheMealDB id of the recipe
     * @return the snapshot taken before the latest edit, or null if there is
     *         nothing to undo
     */
    Recipe.Memento takeLatest(String apiId);
}