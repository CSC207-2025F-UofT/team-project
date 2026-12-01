package interface_adapter.Search;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the search bar View.
 */
public class SearchedViewModel {

    private final List<SearchViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "searched";

    private SearchState state = new SearchState();

    /**
     * returns the current view state
     */
    public SearchState getState() {
        return this.state;
    }

    /**
     * Sets the current view state
     */
    public void setState(SearchState state) {
        this.state = state;
    }

    /**
     * Adds a listener to the list of view model listeners
     */
    public void addListener(SearchViewModelListener listener) {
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