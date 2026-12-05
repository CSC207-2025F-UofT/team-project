package use_case.discover_dishes;

/** Receives individual recipe matches, pagination feedback and search failures. */
public interface DiscoverDishesOutputBoundary {
    /**
     * Presents a matching recipe in its slot on the current page.
     *
     * @param outputData matching recipe and its position on the page
     */
    void prepareSuccessView(DiscoverDishesOutputData outputData);

    /**
     * Reports that the requested page exceeds the available results.
     *
     * @param info feedback text from the search use case
     * @param pages total number of available results pages
     */
    void prepareOutOfScopeView(String info, int pages);

    /**
     * Reports that the search produced no matching dishes.
     *
     * @param info feedback text from the search use case
     */
    void prepareNoDishFoundView(String info);

    /**
     * Reports a failure while retrieving recipes.
     *
     * @param e failure reported by the recipe source
     */
    void prepareNetworkErrorView(ApiException e);
}
