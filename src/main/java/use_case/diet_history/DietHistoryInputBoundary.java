package use_case.diet_history;

/**
 * Input boundary for browsing weekly diet history.
 */
public interface DietHistoryInputBoundary {

    /**
     * Executes the requested use case.
     *
     * @param inputData the use case request
     */
    void execute(DietHistoryInputData inputData);
}
