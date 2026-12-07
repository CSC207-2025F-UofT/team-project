
package interface_adapter.LoggedIn;

import use_case.change_password.ChangePasswordOutputBoundary;
import use_case.change_password.ChangePasswordOutputData;

/**
 * Updates the logged-in state after a password change request.
 */
public class ChangePasswordPresenter
        implements ChangePasswordOutputBoundary {

    /**
     * The view model for the logged-in user.
     */
    private final LoggedInViewModel loggedInViewModel;

    /**
     * Creates a ChangePasswordPresenter with the required view model.
     *
     * @param loggedInModel the view model for the logged-in user
     */
    public ChangePasswordPresenter(
            final LoggedInViewModel loggedInModel) {
        this.loggedInViewModel = loggedInModel;
    }

    /**
     * Updates the view state after a successful password change.
     *
     * @param outputData the successful use case response
     */
    @Override
    public void PrepareSuccessView(
            final ChangePasswordOutputData outputData) {
        loggedInViewModel.getState().setPassword("");
        loggedInViewModel.getState().setPasswordError(null);
        loggedInViewModel.notifyPasswordChangeUpdate();
    }

    /**
     * Updates the view state after a failed password change.
     *
     * @param error the message describing the failure
     */
    @Override
    public void PrepareFailView(final String error) {
        loggedInViewModel.getState().setPasswordError(error);
        loggedInViewModel.notifyPasswordChangeUpdate();
    }
}
