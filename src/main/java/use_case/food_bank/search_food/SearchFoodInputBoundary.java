package use_case.food_bank.search_food;

/**
 * Input boundary for the Search Food use case.
 *
 * <p>Defines the operation available to controllers for
 * searching food items stored in the user's personal food bank.
 *
 * <p>The implementation is responsible for retrieving foods,
 * performing case-insensitive partial-name matching, and
 * passing the search results to the output boundary.
 *
 * <p>This interface follows Clean Architecture by allowing
 * the controller to depend on an abstraction rather than
 * a concrete interactor implementation.
 */
public interface SearchFoodInputBoundary {

    /**
     * Executes the Search Food use case.
     *
     * <p>An empty query returns all saved foods.
     * Nonempty queries are matched against food names
     * using case-insensitive partial matching.
     *
     * @param inputData input containing the user's search query
     */
    void execute(SearchFoodInputData inputData);
}
