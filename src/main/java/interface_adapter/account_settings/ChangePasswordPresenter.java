package interface_adapter.account_settings;

import use_case.change_password.ChangePasswordOutputBoundary;
import use_case.change_password.ChangePasswordOutputData;
import interface_adapter.ViewManagerModel;
import interface_adapter.profile.ProfileViewModel;

/*
 * Adapted from the CSC207 ca-login example:
 * https://github.com/annie-yts/ca-login
 * Changes: updates AccountSettingsViewModel instead of LoggedInViewModel;
 * sets a success message or an error for the view to show as a popup;
 * goes back to Profile after a successful change
 */

/**
 * The Presenter for the Change Password Use Case.
 */
public class ChangePasswordPresenter implements ChangePasswordOutputBoundary {

    private final ViewManagerModel viewManagerModel;
    private final AccountSettingsViewModel accountSettingsViewModel;

    /**
     * Creates the presenter for the Change Password use case.
     *
     * @param viewManagerModel switches which screen is shown
     * @param accountSettingsViewModel the Account Settings screen's view model
     */
    public ChangePasswordPresenter(ViewManagerModel viewManagerModel,
                                   AccountSettingsViewModel accountSettingsViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.accountSettingsViewModel = accountSettingsViewModel;
    }

    @Override
    public void prepareSuccessView(ChangePasswordOutputData outputData) {
        final AccountSettingsState state = accountSettingsViewModel.getState();
        state.setError(null);
        state.setSuccessMessage("Password changed.");
        accountSettingsViewModel.notifyStateChanged();
        // go back to the Profile screen
        viewManagerModel.setState(ProfileViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final AccountSettingsState state = accountSettingsViewModel.getState();
        state.setSuccessMessage(null);
        state.setError(errorMessage);
        accountSettingsViewModel.notifyStateChanged();
    }
}