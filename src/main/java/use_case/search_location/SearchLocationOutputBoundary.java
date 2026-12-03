package use_case.search_location;

/**
 * Output boundary for the Search Location step.
 */
public interface SearchLocationOutputBoundary {

    /**
     * Shows the place that was found.
     * @param outputData the place and its map
     */
    void prepareSuccessView(SearchLocationOutputData outputData);

    /**
     * Shows why no place could be found.
     * @param errorMessage a message for the user
     */
    void prepareFailView(String errorMessage);
}
