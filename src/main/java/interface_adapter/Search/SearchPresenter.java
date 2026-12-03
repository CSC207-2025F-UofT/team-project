package interface_adapter.Search;

import interface_adapter.ViewManagerModel;
import use_case.Search.SearchOutputBoundary;
import use_case.Search.SearchOutputData;

/**
 * The Presenter for the Search Use Case.
 */
public class SearchPresenter implements SearchOutputBoundary {

    private final SearchBarViewModel searchBarViewModel;
    private final SearchedViewModel searchedViewModel;
    private final ViewManagerModel viewManagerModel;

    public SearchPresenter(ViewManagerModel viewManagerModel,
                          SearchBarViewModel searchBarViewModel,
                          SearchedViewModel searchedViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.searchBarViewModel = searchBarViewModel;
        this.searchedViewModel = searchedViewModel;
    }

    /**
     * Prepares the success view for the presenter.
     * @param response the output data
     */
    @Override
    public void prepareSuccessView(SearchOutputData response) {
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
    public void prepareFailView(String error) {

        if (SearchBarViewModel.VIEW_NAME.equals(viewManagerModel.getCurrentViewName())){
            final SearchState searchState = searchBarViewModel.getState();
            searchState.setTitleError(error);
            searchBarViewModel.notifyStateChanged();
        } else{
            final SearchState searchedState = searchedViewModel.getState();
            searchedState.setTitleError(error);
            searchedViewModel.notifyStateChanged();
        }
    }
}
