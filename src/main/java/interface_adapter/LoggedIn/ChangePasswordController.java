
package interface_adapter.LoggedIn;

import use_case.change_password.ChangePasswordInputBoundary;
import use_case.change_password.ChangePasswordInputData;

/**
 * Converts password change requests into input for the use case.
 */
public class ChangePasswordController {

    /**
     * The input boundary for the Change Password Use Case.
     */
    private final ChangePasswordInputBoundary
            userChangePasswordUseCaseInteractor;

    /**
     * Creates a ChangePasswordController with the required dependencies.
     *
     * @param interactor the input boundary for the Change Password Use Case
     */
    public ChangePasswordController(
            final ChangePasswordInputBoundary interactor) {
        this.userChangePasswordUseCaseInteractor = interactor;
    }

    /**
     * Executes the Change Password Use Case.
     *
     * @param password the new password supplied by the user
     * @param username the username associated with the account
     */
    public void execute(final String password, final String username) {
        final ChangePasswordInputData changePasswordInputData =
                new ChangePasswordInputData(username, password);
        userChangePasswordUseCaseInteractor.execute(changePasswordInputData);
    }
}
