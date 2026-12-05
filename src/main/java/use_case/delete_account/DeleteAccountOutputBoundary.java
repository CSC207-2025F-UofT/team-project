package use_case.delete_account;

/**
 * The output boundary for the Delete Account use case.
 */
public interface DeleteAccountOutputBoundary {

    /**
     * Prepares the success view for the Delete Account use case.
     *
     * @param outputData the output data
     */
    void prepareSuccessView(DeleteAccountOutputData outputData);

    /**
     * Prepares the failure view for the Delete Account use case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);

    /**
     * Asks the user for a final confirmation, once their username and password are correct.
     */
    void prepareConfirmView();
}