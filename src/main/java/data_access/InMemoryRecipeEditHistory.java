package data_access;

import entity.Recipe;
import use_case.edit_saved_recipe.RecipeSnapshotRecorder;
import use_case.undo_edit.RecipeSnapshotHistory;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * The caretaker in the Memento pattern: keeps a stack of snapshots per recipe,
 * newest on top, so edits can be undone one at a time. It stores snapshots but
 * never reads them; only Recipe can. Kept in memory, so undo history does not
 * survive a restart.
 */
public class InMemoryRecipeEditHistory implements RecipeSnapshotRecorder, RecipeSnapshotHistory {
    private final Map<String, Deque<Recipe.Memento>> snapshotsByRecipe = new HashMap<>();

    @Override
    public void record(String apiId, Recipe.Memento snapshot) {
        snapshotsByRecipe.computeIfAbsent(apiId, id -> new ArrayDeque<>()).push(snapshot);
    }

    @Override
    public Recipe.Memento takeLatest(String apiId) {
        Deque<Recipe.Memento> snapshots = snapshotsByRecipe.get(apiId);
        if (snapshots == null || snapshots.isEmpty()) {
            return null;
        }
        return snapshots.pop();
    }
}