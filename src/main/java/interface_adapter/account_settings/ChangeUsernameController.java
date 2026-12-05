package interface_adapter.account_settings;

import use_case.change_username.ChangeUsernameInputBoundary;
import use_case.change_username.ChangeUsernameInputData;

/**
 * The controller for the Change Username Use Case.
 */
public class ChangeUsernameController {

    private final ChangeUsernameInputBoundary changeUsernameInteractor;

    /**
     * Creates the controller for the Change Username use case.
     *
     * @param changeUsernameInteractor the Change Username use case
     */
    public ChangeUsernameController(ChangeUsernameInputBoundary changeUsernameInteractor) {
        this.changeUsernameInteractor = changeUsernameInteractor;
    }

    /**
     * Executes the Change Username Use Case.
     *
     * @param currentUsername the logged-in user's username
     * @param newUsername the username to change to
     */
    public void execute(String currentUsername, String newUsername) {
        changeUsernameInteractor.execute(new ChangeUsernameInputData(currentUsername, newUsername));
    }
}