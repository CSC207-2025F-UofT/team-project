package interface_adapter.journal;

import use_case.journal.SearchLocationInputBoundary;
import use_case.journal.SearchLocationInputData;

public class SearchLocationController {

    private final SearchLocationInputBoundary interactor;

    public SearchLocationController(SearchLocationInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String query) {
        interactor.execute(new SearchLocationInputData(query));
    }
}
