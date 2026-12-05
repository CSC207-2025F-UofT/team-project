package interface_adapter.account_settings;

import use_case.delete_account.DeleteAccountInputBoundary;
import use_case.delete_account.DeleteAccountInputData;

/**
 * The controller for the Delete Account Use Case.
 */
public class DeleteAccountController {

    private final DeleteAccountInputBoundary deleteAccountInteractor;

    /**
     * Creates the controller for the Delete Account use case.
     *
     * @param deleteAccountInteractor the Delete Account use case
     */
    public DeleteAccountController(DeleteAccountInputBoundary deleteAccountInteractor) {
        this.deleteAccountInteractor = deleteAccountInteractor;
    }

    /**
     * Executes the Delete Account Use Case.
     *
     * @param currentUsername the logged-in user's username
     * @param enteredUsername the username the user typed to confirm
     * @param password the password the user typed to confirm
     */
    public void execute(String currentUsername, String enteredUsername, String password) {
        deleteAccountInteractor.execute(
                new DeleteAccountInputData(currentUsername, enteredUsername, password, false));
    }

    /**
     * Deletes the account after the user said yes to the final confirmation.
     *
     * @param currentUsername the logged-in user's username
     * @param enteredUsername the username the user typed to confirm
     * @param password the password the user typed to confirm
     */
    public void confirm(String currentUsername, String enteredUsername, String password) {
        deleteAccountInteractor.execute(
                new DeleteAccountInputData(currentUsername, enteredUsername, password, true));
    }
}