package interface_adapter.body_code_search;

import java.util.Objects;

/** Handles presentation-mode changes for the major- and small-body search cards. */
public class SearchModeController {
    private final SearchViewModel searchViewModel;

    /** Creates the controller for the given search dialog view model. */
    public SearchModeController(SearchViewModel searchViewModel) {
        this.searchViewModel = Objects.requireNonNull(searchViewModel, "searchViewModel must not be null");
    }

    /** Selects a search mode while preserving whether the dialog is currently displayed. */
    public void selectMode(SearchState.SearchModes searchMode) {
        Objects.requireNonNull(searchMode, "searchMode must not be null");
        SearchState currentState = searchViewModel.getState();
        searchViewModel.setState(new SearchState(searchMode, currentState.getIsDisplayed()));
        searchViewModel.notifyStateChanged();
    }
}