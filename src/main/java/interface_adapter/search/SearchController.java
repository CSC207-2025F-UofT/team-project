package interface_adapter.search;

import use_case.Search.SearchInputBoundary;
import use_case.Search.SearchInputData;

/**
 * The controller for the Search Use Case.
 */
public class SearchController {

    /**
     * the searchInteractor
     */
    private final SearchInputBoundary searchInteractor;

    /**
     * the constructor of the class
     * @param newSearchInteractor the newSearchInteractor
     * to set the instance variable
     */
    public SearchController(final SearchInputBoundary newSearchInteractor) {
        this.searchInteractor = newSearchInteractor;
    }

    /**
     * Executes the Search Use Case.
     * @param title the title of the movie to be searched
     */
    public void execute(final String title) {

        final SearchInputData searchInputData = new SearchInputData(title);
        searchInteractor.execute(searchInputData);
    }
}
