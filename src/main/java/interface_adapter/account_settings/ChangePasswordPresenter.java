package interface_adapter.account_settings;

import use_case.change_password.ChangePasswordOutputBoundary;
import use_case.change_password.ChangePasswordOutputData;

/*
 * Adapted from the CSC207 ca-login example:
 * https://github.com/annie-yts/ca-login
 * Changes: updates AccountSettingsViewModel instead of LoggedInViewModel;
 * sets a success message or an error for the view to show as a popup.
 */

/**
 * The Presenter for the Change Password Use Case.
 */
public class ChangePasswordPresenter implements ChangePasswordOutputBoundary {

    private final AccountSettingsViewModel accountSettingsViewModel;

    public ChangePasswordPresenter(AccountSettingsViewModel accountSettingsViewModel) {
        this.accountSettingsViewModel = accountSettingsViewModel;
    }

    @Override
    public void prepareSuccessView(ChangePasswordOutputData outputData) {
        final AccountSettingsState state = accountSettingsViewModel.getState();
        state.setError(null);
        state.setSuccessMessage("Password changed.");
        accountSettingsViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final AccountSettingsState state = accountSettingsViewModel.getState();
        state.setSuccessMessage(null);
        state.setError(errorMessage);
        accountSettingsViewModel.notifyStateChanged();
    }
}