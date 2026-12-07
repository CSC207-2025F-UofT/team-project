package interface_adapter.Favorite;

import java.util.ArrayList;
import java.util.List;

/** Holds the result state that the view displays after a favourite request. */
public class FavoriteViewModel {
    /** Most recently published result. */
    private FavoriteState currentState = new FavoriteState("", 0, "", false);
    /** Observers registered for result changes. */
    private final List<FavoriteViewModelListener> listeners = new ArrayList<>();

    /**
     * Returns the latest add-to-favorites state.
     *
     * @return the most recently published state
     */
    public FavoriteState getState() {
        return currentState;
    }

    /**
     * Publishes the new state to the registered listeners.
     *
     * @param state latest result of an add request
     */
    public void setState(final FavoriteState state) {
        if (state == null) {
            throw new IllegalArgumentException("Favorite state cannot be null");
        }
        currentState = state;
        for (FavoriteViewModelListener listener : new ArrayList<>(listeners)) {
            listener.onFavoriteStateChanged(state);
        }
    }

    /**
     * Registers a listener once; ignores null listeners.
     *
     * @param listener observer of favorite state changes
     */
    public void addListener(final FavoriteViewModelListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Stops delivering state changes to the specified listener.
     *
     * @param listener observer of favorite state changes
     */
    public void removeListener(final FavoriteViewModelListener listener) {
        listeners.remove(listener);
    }
}
