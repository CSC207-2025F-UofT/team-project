package interface_adapter.account_settings;

import interface_adapter.ViewManagerModel;
import interface_adapter.home.HomeState;
import interface_adapter.home.HomeViewModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.profile.ProfileState;
import interface_adapter.profile.ProfileViewModel;
import use_case.delete_account.DeleteAccountOutputBoundary;
import use_case.delete_account.DeleteAccountOutputData;

/**
 * The Presenter for the Delete Account Use Case.
 */
public class DeleteAccountPresenter implements DeleteAccountOutputBoundary {

    private final ViewManagerModel viewManagerModel;
    private final HomeViewModel homeViewModel;
    private final ProfileViewModel profileViewModel;
    private final AccountSettingsViewModel accountSettingsViewModel;
    private final LoginViewModel loginViewModel;

    /**
     * Creates the presenter for the Delete Account use case.
     *
     * @param viewManagerModel switches which screen is shown
     * @param homeViewModel the Home screen's view model
     * @param profileViewModel the Profile screen's view model
     * @param accountSettingsViewModel the Account Settings screen's view model
     * @param loginViewModel the Login screen's view model
     */
    public DeleteAccountPresenter(ViewManagerModel viewManagerModel,
                                  HomeViewModel homeViewModel,
                                  ProfileViewModel profileViewModel,
                                  AccountSettingsViewModel accountSettingsViewModel,
                                  LoginViewModel loginViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.homeViewModel = homeViewModel;
        this.profileViewModel = profileViewModel;
        this.accountSettingsViewModel = accountSettingsViewModel;
        this.loginViewModel = loginViewModel;
    }

    @Override
    public void prepareSuccessView(DeleteAccountOutputData outputData) {
        // show the success popup on Account Settings
        final AccountSettingsState accountSettingsState = accountSettingsViewModel.getState();
        accountSettingsState.setError(null);
        accountSettingsState.setSuccessMessage("Account deleted.");
        accountSettingsViewModel.notifyStateChanged();

        // nobody is logged in any more, so clear the username everywhere
        accountSettingsState.setUsername("");

        final HomeState homeState = homeViewModel.getState();
        homeState.setUsername("");
        homeViewModel.notifyStateChanged();

        final ProfileState profileState = profileViewModel.getState();
        profileState.setUsername("");
        profileViewModel.notifyStateChanged();

        final LoginState loginState = loginViewModel.getState();
        loginState.setUsername("");
        loginState.setPassword("");
        loginViewModel.notifyStateChanged();

        // go to the Log In screen
        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final AccountSettingsState state = accountSettingsViewModel.getState();
        state.setSuccessMessage(null);
        state.setError(errorMessage);
        accountSettingsViewModel.notifyStateChanged();
    }

    @Override
    public void prepareConfirmView() {
        final AccountSettingsState state = accountSettingsViewModel.getState();
        state.setConfirmDelete(true);
        accountSettingsViewModel.notifyStateChanged();
    }
}