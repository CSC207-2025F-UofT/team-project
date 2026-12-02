package interface_adapter.view_recipe_details;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for View Recipe Details. Holds the current state and tells
 * its listeners when the state changes.
 */
public class RecipeDetailsViewModel {

    private final List<RecipeDetailsViewModelListener> listeners = new ArrayList<>();

    private RecipeDetailsState state = new RecipeDetailsState();

    /**
     * Returns the current state.
     *
     * @return the current Recipe Details state
     */
    public RecipeDetailsState getState() {
        return state;
    }

    /**
     * Replaces the current state.
     *
     * @param state the new state
     */
    public void setState(RecipeDetailsState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be told when the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(RecipeDetailsViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the state changed.
     */
    public void notifyStateChanged() {
        for (RecipeDetailsViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
