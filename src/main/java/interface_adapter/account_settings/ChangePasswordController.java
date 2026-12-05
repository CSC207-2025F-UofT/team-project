package interface_adapter.account_settings;

import use_case.change_password.ChangePasswordInputBoundary;
import use_case.change_password.ChangePasswordInputData;

/*
 * Adapted from the CSC207 ca-login example:
 * https://github.com/annie-yts/ca-login
 * Changes: also takes the current password and the confirmed new password.
 */

/** The controller for the Change Password Use Case. */
public class ChangePasswordController {

    private final ChangePasswordInputBoundary changePasswordInteractor;

    /**
     * Creates the controller for the Change Password use case.
     *
     * @param changePasswordInteractor the Change Password use case
     */
    public ChangePasswordController(ChangePasswordInputBoundary changePasswordInteractor) {
        this.changePasswordInteractor = changePasswordInteractor;
    }

    /**
     * Executes the Change Password Use Case.
     *
     * @param username the logged-in user's username
     * @param currentPassword the password the user has now
     * @param newPassword the new password
     * @param repeatNewPassword the new password typed again
     */
    public void execute(
            String username, String currentPassword, String newPassword, String repeatNewPassword) {
        final ChangePasswordInputData inputData =
                new ChangePasswordInputData(
                        username, currentPassword, newPassword, repeatNewPassword);
        changePasswordInteractor.execute(inputData);
    }
}
