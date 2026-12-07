package use_case.Search;

/**
 * The Search Use Case input boundary.
 */
public interface SearchInputBoundary {

    /**
     * Execute the Search Use Case.
     * @param searchInputData the input data for this use case
     */
    void execute(SearchInputData searchInputData);

}
