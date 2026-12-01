package interface_adapter.edit_saved_recipe;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for Edit Saved Recipe. Holds the current state and tells its
 * listeners when the state changes.
 */
public class EditSavedRecipeViewModel {

    private final List<EditSavedRecipeViewModelListener> listeners = new ArrayList<>();

    private EditSavedRecipeState state = new EditSavedRecipeState();

    /**
     * Returns the current state.
     *
     * @return the current Edit Saved Recipe state
     */
    public EditSavedRecipeState getState() {
        return state;
    }

    /**
     * Replaces the current state.
     *
     * @param state the new state
     */
    public void setState(EditSavedRecipeState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be told when the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(EditSavedRecipeViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the state changed.
     */
    public void notifyStateChanged() {
        for (EditSavedRecipeViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
