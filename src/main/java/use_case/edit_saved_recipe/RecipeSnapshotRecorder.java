package use_case.edit_saved_recipe;

import entity.Recipe;

/**
 * Where Edit Saved Recipe leaves a snapshot of a recipe just before changing it,
 * so the edit can be undone later. The caretaker in the Memento pattern
 * implements this.
 */
public interface RecipeSnapshotRecorder {

    /**
     * Keeps a snapshot of a recipe as it was before an edit.
     *
     * @param apiId    the TheMealDB id of the recipe
     * @param snapshot the recipe's state before the edit
     */
    void record(String apiId, Recipe.Memento snapshot);
}
