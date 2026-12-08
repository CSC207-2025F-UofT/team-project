package use_case.diet_history;

/**
 * Defines presentation operations for weekly diet history.
 */
public interface DietHistoryOutputBoundary {

    /**
     * Publishes the successful use case result.
     *
     * @param outputData the use case result
     */
    void prepareSuccessView(DietHistoryOutputData outputData);

    /**
     * Publishes an error message for an unsuccessful request.
     *
     * @param errorMessage the error message to display
     */
    void prepareFailView(String errorMessage);
}
