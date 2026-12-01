package interface_adapter.undo_edit;

import java.util.ArrayList;
import java.util.List;

/**
 * The view model for Undo Edit. Holds the result message of the last undo and
 * tells its listeners when it changes.
 */
public class UndoEditViewModel {

    private final List<UndoEditViewModelListener> listeners = new ArrayList<>();
    private UndoEditState state = new UndoEditState();

    /**
     * Returns the current state.
     *
     * @return the current Undo Edit state
     */
    public UndoEditState getState() {
        return state;
    }

    /**
     * Replaces the current state.
     *
     * @param state the new state
     */
    public void setState(UndoEditState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be told when the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(UndoEditViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the state changed.
     */
    public void notifyStateChanged() {
        for (UndoEditViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}

