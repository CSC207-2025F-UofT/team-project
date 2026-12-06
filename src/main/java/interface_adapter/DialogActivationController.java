package interface_adapter;


import interface_adapter.body_code_search.SearchState;
import interface_adapter.body_code_search.SearchViewModel;

/**
 * Creates a new Java dialog popup without impacting the current view of the main window.
 */
public class DialogActivationController {

    private final SearchViewModel searchViewModel;

    public DialogActivationController(SearchViewModel searchViewModel) {
        this.searchViewModel = searchViewModel;
    }

    public void activateDialog() {
        SearchState currentSearchState = searchViewModel.getState();
        searchViewModel.setState(new SearchState(currentSearchState.getSearchMode(), true));
        searchViewModel.notifyStateChanged();
    }

    public void deactivateDialog() {
        SearchState currentSearchState = searchViewModel.getState();
        searchViewModel.setState(new SearchState(currentSearchState.getSearchMode(), false));
        searchViewModel.notifyStateChanged();
    }
}
