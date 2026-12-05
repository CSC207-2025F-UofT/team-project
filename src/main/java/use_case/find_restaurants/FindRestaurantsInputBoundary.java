package use_case.find_restaurants;

/** Input boundary for the Find Restaurants use case. */
public interface FindRestaurantsInputBoundary {
    /**
     * Runs the search.
     *
     * @param inputData the search details
     */
    void execute(FindRestaurantsInputData inputData);
}
