package interface_adapter.edit_saved_recipe;

/**
 * Something that wants to know when the Edit Saved Recipe state changes, such
 * as the edit screen.
 */
public interface EditSavedRecipeViewModelListener {

    /**
     * The Edit Saved Recipe state was updated.
     */
    void stateChanged();
}
