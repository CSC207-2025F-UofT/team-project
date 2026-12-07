package interface_adapter.search;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the search bar View.
 */
public class SearchBarViewModel {
    /**
     * The name of the searched view.
     */
    public static final String VIEW_NAME = "search";

    /**
     * The list of listeners.
     */
    private final List<SearchViewModelListener> listeners = new ArrayList<>();

    /**
     * The current state.
     */

    private SearchState state = new SearchState();

    /**
     * returns the current view state
     * @return the current state
     */
    public SearchState getState() {
        return this.state;
    }

    /**
     * Sets the current view state
     * @param newState the new search state
     */
    public void setState(final SearchState newState) {
        this.state = newState;
    }

    /**
     * Adds a listener to the list of view model listeners
     * @param listener the listener to add to listeners
     */
    public void addListener(final SearchViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * notifies the listeners a change in state
     */
    public void notifyStateChanged() {
        for (SearchViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

}
