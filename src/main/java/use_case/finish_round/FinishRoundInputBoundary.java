package use_case.finish_round;

/**
 * Input boundary for the finish round use case
 */
public interface FinishRoundInputBoundary {
    /**
     * Executes the finish round use case
     * @param inputData the input data
     */
    void execute(FinishRoundInputData inputData);
}
