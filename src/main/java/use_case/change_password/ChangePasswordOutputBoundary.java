package use_case.change_password;

/**
 * The output boundary for the Change Password use case.
 */
public interface ChangePasswordOutputBoundary {

    /**
     * Prepares the success view for the Change Password use case.
     *
     * @param outputData the output data
     */
    void prepareSuccessView(ChangePasswordOutputData outputData);

    /**
     * Prepares the failure view for the Change Password use case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}