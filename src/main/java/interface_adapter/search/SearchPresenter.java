package interface_adapter.search;

import interface_adapter.ViewManagerModel;
import use_case.Search.SearchOutputBoundary;
import use_case.Search.SearchOutputData;

/**
 * The Presenter for the Search Use Case.
 */
public class SearchPresenter implements SearchOutputBoundary {

    /**
     * the searchBarViewModel
     */
    private final SearchBarViewModel searchBarViewModel;

    /**
     * the searchedViewModel
     */
    private final SearchedViewModel searchedViewModel;

    /**
     * the viewManagerModel
     */
    private final ViewManagerModel viewManagerModel;

    /**
     * The constructor of the class
     * @param newViewManagerModel is the viewManagerModel
     * @param newSearchBarViewModel is the searchBarViewModel
     * @param newSearchedViewModel is the searchedViewModel
     */
    public SearchPresenter(final ViewManagerModel newViewManagerModel,
                          final SearchBarViewModel newSearchBarViewModel,
                          final SearchedViewModel newSearchedViewModel) {
        this.viewManagerModel = newViewManagerModel;
        this.searchBarViewModel = newSearchBarViewModel;
        this.searchedViewModel = newSearchedViewModel;
    }

    /**
     * Prepares the success view for the presenter.
     * @param response the output data
     */
    @Override
    public void prepareSuccessView(final SearchOutputData response) {
        // On success, update the searchedViewModel's state
        final SearchState searchedState = searchedViewModel.getState();
        searchedState.setOutputMovieData(response.getOutputList());
        searchedState.setTitleError("");
        this.searchedViewModel.notifyStateChanged();

        // and clear everything from the searchBarViewModel's state
        this.searchBarViewModel.setState(new SearchState());
        this.searchBarViewModel.notifyStateChanged();

        // switch to the searched view
        this.viewManagerModel.setState(SearchedViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }

    /**
     * Prepares the failure view for the presenter.
     * @param error the explanation of the failure
     */
    @Override
    public void prepareFailView(final String error) {

        if (SearchBarViewModel.VIEW_NAME.equals(
                viewManagerModel.getCurrentViewName())) {
            final SearchState searchState = searchBarViewModel.getState();
            searchState.setTitleError(error);
            searchBarViewModel.notifyStateChanged();
        } else {
            final SearchState searchedState = searchedViewModel.getState();
            searchedState.setTitleError(error);
            searchedViewModel.notifyStateChanged();
        }
    }
}
