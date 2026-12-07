package use_case.diet_history;

/**
 * Defines presentation operations for weekly diet history.
 */
public interface DietHistoryOutputBoundary {

    void prepareSuccessView(DietHistoryOutputData outputData);

    void prepareFailView(String errorMessage);
}
