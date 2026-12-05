package use_case.delete_account;

/**
 * The input boundary for the Delete Account use case.
 */
public interface DeleteAccountInputBoundary {

    /**
     * Executes the delete account use case.
     *
     * @param deleteAccountInputData the input data
     */
    void execute(DeleteAccountInputData deleteAccountInputData);
}