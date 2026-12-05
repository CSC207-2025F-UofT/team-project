package use_case.change_username;

/**
 * The output boundary for the Change Username use case.
 */
public interface ChangeUsernameOutputBoundary {

    /**
     * Prepares the success view for the Change Username use case.
     *
     * @param outputData the output data
     */
    void prepareSuccessView(ChangeUsernameOutputData outputData);

    /**
     * Prepares the failure view for the Change Username use case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}