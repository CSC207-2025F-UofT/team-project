package use_case.body_code_search;

import java.util.Objects;

/** Coordinates a body search and sends normalized results to the output boundary. */
public class SearchInteractor implements SearchInputBoundary {
    private final SearchGateway searchGateway;
    private final SearchOutputBoundary outputBoundary;

    /** Creates an interactor with its output presenter and search gateway. */
    public SearchInteractor(SearchGateway searchGateway, SearchOutputBoundary outputBoundary) {
        this.searchGateway = Objects.requireNonNull(searchGateway, "searchGateway must not be null");
        this.outputBoundary = Objects.requireNonNull(outputBoundary, "outputBoundary must not be null");
    }

    /** Executes the search request and presents the gateway's normalized output. */
    @Override
    public void execute(SearchInputData searchInputData) {
        Objects.requireNonNull(searchInputData, "searchInputData must not be null");
        outputBoundary.presentSearchResults(searchGateway.search(searchInputData));
    }
}
