package use_case.food_bank.search_food;

/**
 * Output boundary for the Search Food use case.
 *
 * <p>Defines how the Search Food interactor communicates
 * search results to the presentation layer.
 *
 * <p>The implementation is responsible for preparing
 * the search results for display through the corresponding
 * view model.
 *
 * <p>This interface follows Clean Architecture by allowing
 * the interactor to depend on an abstraction rather than
 * directly on a concrete presenter or Swing component.
 */
public interface SearchFoodOutputBoundary {

    /**
     * Presents the results of a successful food search.
     *
     * <p>The output data contains the matching food entries
     * and a message describing the search results.
     *
     * <p>An empty list is a valid successful result when
     * no foods match the search query.
     *
     * @param outputData search results to present
     */
    void prepareSuccessView(SearchFoodOutputData outputData);

    /**
     * Presents an error encountered during food searching.
     *
     * <p>Used when the search cannot be completed, such as
     * when the food repository fails to retrieve its data.
     *
     * @param errorMessage message describing the failure
     */
    void prepareFailView(String errorMessage);
}
