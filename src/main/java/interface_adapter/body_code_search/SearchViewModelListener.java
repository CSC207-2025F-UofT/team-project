package interface_adapter.body_code_search;

/** Listener notified when search-dialog presentation state changes. */
public interface SearchViewModelListener {

    /** Refreshes the search view from its view model. */
    public void stateChanged();
}
