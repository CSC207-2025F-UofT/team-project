package interface_adapter.food_bank.search_food;

import use_case.food_bank.search_food.SearchFoodInputBoundary;
import use_case.food_bank.search_food.SearchFoodInputData;

/**
 * Controller for the Search Food use case.
 *
 * <p>Receives search requests from the presentation layer
 * and delegates them to the Search Food input boundary.
 *
 * <p>The controller constructs the appropriate input data
 * and does not perform food searching, filtering, or
 * repository operations itself.
 *
 * <p>This class follows Clean Architecture by depending
 * on the Search Food input boundary rather than directly
 * on the concrete interactor implementation.
 */
public class SearchFoodController {

    /** Input boundary responsible for executing food searches. */
    private final SearchFoodInputBoundary interactor;

    /**
     * Constructs the Search Food controller.
     *
     * @param interactor input boundary for the Search Food use case
     * @throws IllegalArgumentException if the interactor is null
     */
    public SearchFoodController(SearchFoodInputBoundary interactor) {
        if (interactor == null) {
            throw new IllegalArgumentException(
                    "Search Food input boundary cannot be null.");
        }

        this.interactor = interactor;
    }

    /**
     * Executes a search using the provided query.
     *
     * <p>The query is wrapped in a SearchFoodInputData
     * object before being passed to the input boundary.
     *
     * <p>Empty or null queries are supported and represent
     * a request to retrieve all stored foods.
     *
     * @param query food name or partial name to search for
     */
    public void execute(String query) {
        SearchFoodInputData inputData =
                new SearchFoodInputData(query);

        interactor.execute(inputData);
    }
}
