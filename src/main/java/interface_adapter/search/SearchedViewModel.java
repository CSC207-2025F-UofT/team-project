package interface_adapter.search;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the search bar View.
 */
public class SearchedViewModel {

    /**
     * The view name.
     */

    public static final String VIEW_NAME = "searched";

    /**
     * The listeners of the view model.
     */

    private final List<SearchViewModelListener> listeners = new ArrayList<>();

    /**
     * The current search state.
     */
    private SearchState state = new SearchState();

    /**
     * returns the current view state
     * @return the current search state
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
     * @param listener to add to the listeners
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
