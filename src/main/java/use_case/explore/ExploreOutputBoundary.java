package use_case.explore;

/**
 * The Output Boundary for the Explore Use Case.
 */
public interface ExploreOutputBoundary {
    /**
     * Prepares the success view for the Explore Use Case.
     * @param outputData The output data.
     */
    void prepareSuccessView(ExploreOutputData outputData);

    /**
     * Prepares the failure view for the Explore Use Case.
     * @param errorMessage The explanation of the failure.
     */
    void prepareFailView(String errorMessage);
}
