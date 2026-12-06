package use_case.finish_round;

/**
 * output boundary for the finish round use case
 */
public interface FinishRoundOutputBoundary {
    /**
     * prepares the success view for the finish round use case
     * @param outputData the output data
     */
    void prepareSuccessView(FinishRoundOutputData outputData);
}
