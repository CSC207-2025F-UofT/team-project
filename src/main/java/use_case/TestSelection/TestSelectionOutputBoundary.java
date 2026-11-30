package use_case.TestSelection;

/**
 * The Output Boundary for the Test Selection Use Case.
 */

public interface TestSelectionOutputBoundary {

    /**
     * Prepares the success view for Choosing Cognitive Test Use Case
     * @param outputData the output data
     */
    void prepareSuccessView(TestSelectionOutputData outputData);

    /**
     * Prepares the failure view for the Choosing Cognitive Test Use Case
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);

    /**
     * Prepares the view for choosing to go back to the Main Menu View
     */
    void prepareChangeToHomeView(TestSelectionOutputData outputData);
}
