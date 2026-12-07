package interface_adapter.ManageWatchlist;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages the state and listeners for the Manage Watchlist use case.
 */
public final class ManageWatchlistViewModel {

    /** The registered view model listeners. */
    private final List<ManageWatchlistViewModelListener> listeners =
            new ArrayList<>();

    /** The current manage watchlist state. */
    private ManageWatchlistState state = new ManageWatchlistState();

    /**
     * Returns the current state.
     *
     * @return the current state
     */
    public ManageWatchlistState getState() {
        return state;
    }

    /**
     * Updates the current state.
     *
     * @param newState the new state
     */
    public void setState(final ManageWatchlistState newState) {
        this.state = newState;
    }

    /**
     * Registers a view that wants to be notified when the state changes.
     *
     * @param listener the view
     */
    public void addListener(
            final ManageWatchlistViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered views that the state changed.
     */
    public void fireStateChanged() {
        for (ManageWatchlistViewModelListener listener : listeners) {
            listener.onManageWatchlistStateChanged(state);
        }
    }
}
