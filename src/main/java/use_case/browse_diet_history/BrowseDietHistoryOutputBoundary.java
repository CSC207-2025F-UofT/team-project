package use_case.browse_diet_history;

/**
 * Defines presentation operations for weekly diet history.
 */
public interface BrowseDietHistoryOutputBoundary {

    void prepareSuccessView(BrowseDietHistoryOutputData outputData);

    void prepareFailView(String errorMessage);
}
