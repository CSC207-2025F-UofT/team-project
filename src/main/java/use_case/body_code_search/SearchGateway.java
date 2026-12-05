package use_case.body_code_search;

/** Port used by the search use case to retrieve and normalize body-search results. */
public interface SearchGateway {
    /** Executes a search request and returns normalized tabular results. */
    SearchOutputData search(SearchInputData inputData);
}