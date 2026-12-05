package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.home.HomeState;
import interface_adapter.home.HomeViewModel;
import interface_adapter.profile.ProfileState;
import interface_adapter.profile.ProfileViewModel;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.account_settings.AccountSettingsState;
import interface_adapter.account_settings.AccountSettingsViewModel;

/*
 * Adapted from the CSC207 ca-login example:
 * https://github.com/annie-yts/ca-login
 * Changes: switches to the Home view instead of LoggedIn (sets the username on Home, Profile and
 * Account Settings);
 * adds switchToSignupView().
 */

/**
 * The Presenter for the Login Use Case.
 */
public class LoginPresenter implements LoginOutputBoundary {

    private final LoginViewModel loginViewModel;
    private final HomeViewModel homeViewModel;
    private final ProfileViewModel profileViewModel;
    private final ViewManagerModel viewManagerModel;
    private final AccountSettingsViewModel accountSettingsViewModel;

    /**
     * Creates the presenter for the Login use case.
     *
     * @param viewManagerModel switches which screen is shown
     * @param homeViewModel the Home screen's view model
     * @param profileViewModel the Profile screen's view model
     * @param accountSettingsViewModel the Account Settings screen's view model
     * @param loginViewModel the Login screen's view model
     */
    public LoginPresenter(ViewManagerModel viewManagerModel,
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
    public void prepareSuccessView(LoginOutputData response) {
        // On success, show the username on Home and on Profile
        final HomeState homeState = homeViewModel.getState();
        homeState.setUsername(response.getUsername());
        this.homeViewModel.notifyStateChanged();

        final ProfileState profileState = profileViewModel.getState();
        profileState.setUsername(response.getUsername());
        this.profileViewModel.notifyStateChanged();

        final AccountSettingsState accountSettingsState = accountSettingsViewModel.getState();
        accountSettingsState.setUsername(response.getUsername());
        this.accountSettingsViewModel.notifyStateChanged();

        // and clear everything from the LoginViewModel's state
        this.loginViewModel.setState(new LoginState());
        this.loginViewModel.notifyStateChanged();

        // switch to the home view
        this.viewManagerModel.setState(HomeViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setLoginError(error);
        loginViewModel.notifyStateChanged();
    }

    @Override
    public void switchToSignupView() {
        viewManagerModel.setState(SignupViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}