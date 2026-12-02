package use_case.AttentionTest;

/**
 * The Output Boundary for the Attention Use Case.
 */

public interface AttentionTestOutputBoundary {

    /**
     * Starts the memory test.
     * @param outputData the output data
     */
    void prepareTestView(AttentionTestOutputData outputData);

    /**
     * User sees a new round
     * @param outputData the output data
     */
    void showRound(AttentionTestOutputData outputData);

    /**
     * Prepares the view for each round i.e. hide targets and objects from previous rounds
     */
    void hideTargets();

    /**
     * Update user score from each round
     * @param outputData the output data
     */
    void updateScore(AttentionTestOutputData outputData);

    /**
     * User sees their final result.
     */
    void prepareSuccessView(AttentionTestOutputData outputData);

    /**
     * Prepares the view for choosing to go back to the Main Menu View
     */
    void prepareChangeToHomeView(String outputData);

}
