package interface_adapter.search_location;

import use_case.search_location.SearchLocationInputBoundary;
import use_case.search_location.SearchLocationInputData;

/**
 * Turns the journal view's Find action into a call to the Search Location use case.
 */
public class SearchLocationController {
    private final SearchLocationInputBoundary interactor;

    public SearchLocationController(SearchLocationInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Looks up a place.
     * @param query what the user typed into the Location field
     */
    public void execute(String query) {
        interactor.execute(new SearchLocationInputData(query));
    }
}
