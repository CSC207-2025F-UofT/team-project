package use_case.upload;

/**
 * The Output Boundary for the Upload Use Case.
 */
public interface UploadOutputBoundary {
    /**
     * Prepares the success view for the Upload Use Case.
     * @param outputData The output data.
     */
    void prepareSuccessView(UploadOutputData outputData);

    /**
     * Prepares the failure view for the Upload Use Case.
     * @param errorMessage The explanation of the failure.
     */
    void prepareFailView(String errorMessage);
}
