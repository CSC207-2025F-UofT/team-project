package interface_adapter.body_code_search;

import use_case.body_code_search.SearchOutputData;

import java.util.ArrayList;
import java.util.List;

/** Holds presentation state and normalized results for the search dialog. */
public class SearchViewModel {
    private SearchState state = new SearchState();
    private SearchOutputData searchOutputData;


    private final List<SearchViewModelListener> listeners = new ArrayList<>();

    /** Returns the current dialog display and mode state. */
    public SearchState getState() { return this.state; }

    /** Replaces the dialog state. */
    public void setState(SearchState state) {
        this.state = state;
    }

    /** Returns the latest result table, or {@code null} before a search completes. */
    public SearchOutputData getSearchOutputData() {
        return searchOutputData;
    }

    /** Stores the latest normalized result table. */
    public void setSearchOutputData(SearchOutputData searchOutputData) {
        this.searchOutputData = searchOutputData;
    }

    /** Registers a view that should be notified when presentation state changes. */
    public void addListener(SearchViewModelListener listener) {
        listeners.add(listener);
    }

    /** Notifies all registered search views that state or results changed. */
    public void notifyStateChanged() {
        for (SearchViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
