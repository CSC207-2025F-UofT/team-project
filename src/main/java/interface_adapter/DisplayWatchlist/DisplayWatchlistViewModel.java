package interface_adapter.DisplayWatchlist;

import java.util.ArrayList;
import java.util.List;

/**
 * View model for the watchlist page.
 */
public final class DisplayWatchlistViewModel {

    /** The name of the watchlist view. */
    public static final String VIEW_NAME = "watchlist";

    /** The registered watchlist listeners. */
    private final List<WatchlistViewModelListener> listeners =
            new ArrayList<>();

    /** The current watchlist state. */
    private WatchlistState state = new WatchlistState();

    /**
     * Returns the view name.
     *
     * @return the view name
     */
    public String getViewName() {
        return VIEW_NAME;
    }

    /**
     * Returns the current watchlist state.
     *
     * @return the current state
     */
    public WatchlistState getState() {
        return state;
    }

    /**
     * Updates the watchlist state.
     *
     * @param newState the new state
     */
    public void setState(final WatchlistState newState) {
        this.state = newState;
    }

    /**
     * Registers a view that wants to be notified when the watchlist changes.
     *
     * @param listener the view
     */
    public void addListener(final WatchlistViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered views that the watchlist changed.
     */
    public void fireStateChanged() {
        for (WatchlistViewModelListener listener : listeners) {
            listener.onWatchlistStateChanged(state);
        }
    }
}
