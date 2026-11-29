package interface_adapter.account_settings;

import use_case.delete_account.DeleteAccountInputBoundary;
import use_case.delete_account.DeleteAccountInputData;

/**
 * The controller for the Delete Account Use Case.
 */
public class DeleteAccountController {

    private final DeleteAccountInputBoundary deleteAccountInteractor;

    public DeleteAccountController(DeleteAccountInputBoundary deleteAccountInteractor) {
        this.deleteAccountInteractor = deleteAccountInteractor;
    }

    /**
     * Executes the Delete Account Use Case.
     * @param username the logged-in user's username
     * @param password the password the user typed to confirm
     */
    public void execute(String username, String password) {
        deleteAccountInteractor.execute(new DeleteAccountInputData(username, password));
    }
}