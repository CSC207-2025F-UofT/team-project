package use_case.find_restaurants;

/** Output boundary for the Find Restaurants use case. */
public interface FindRestaurantsOutputBoundary {
    /**
     * Shows the restaurants found.
     *
     * @param outputData the results
     */
    void prepareSuccessView(FindRestaurantsOutputData outputData);

    /**
     * Shows why the search failed.
     *
     * @param errorMessage the message to show
     */
    void prepareFailView(String errorMessage);
}
