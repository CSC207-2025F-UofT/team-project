package interface_adapter.logout;

import interface_adapter.ViewManagerModel;
import interface_adapter.find_restaurants.FindRestaurantsViewModel;
import interface_adapter.home.HomeState;
import interface_adapter.home.HomeViewModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.profile.ProfileState;
import interface_adapter.profile.ProfileViewModel;
import use_case.logout.LogoutOutputBoundary;
import use_case.logout.LogoutOutputData;
import interface_adapter.account_settings.AccountSettingsState;
import interface_adapter.account_settings.AccountSettingsViewModel;

/*
 * Adapted from the CSC207 ca-login example:
 * https://github.com/annie-yts/ca-login
 * Changes: uses the Home and Profile views instead of LoggedIn; completes the lab's TODOs
 * (clears the home, profile and account settings state and clears the login screen).
 */

/**
 * The Presenter for the Logout Use Case.
 */
public class LogoutPresenter implements LogoutOutputBoundary {

    private final HomeViewModel homeViewModel;
    private final ProfileViewModel profileViewModel;
    private final ViewManagerModel viewManagerModel;
    private final LoginViewModel loginViewModel;
    private final FindRestaurantsViewModel findRestaurantsViewModel;
    private final AccountSettingsViewModel accountSettingsViewModel;

    /**
     * Creates the presenter for the Logout use case.
     *
     * @param viewManagerModel switches which screen is shown
     * @param homeViewModel the Home screen's view model
     * @param profileViewModel the Profile screen's view model
     * @param accountSettingsViewModel the Account Settings screen's view model
     * @param loginViewModel the Login screen's view model
     * @param findRestaurantsViewModel the Find Restaurants screen's view model, cleared on logout
     */
    public LogoutPresenter(ViewManagerModel viewManagerModel,
                           HomeViewModel homeViewModel,
                           ProfileViewModel profileViewModel,
                           AccountSettingsViewModel accountSettingsViewModel,
                           LoginViewModel loginViewModel,
                           FindRestaurantsViewModel findRestaurantsViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.homeViewModel = homeViewModel;
        this.profileViewModel = profileViewModel;
        this.accountSettingsViewModel = accountSettingsViewModel;
        this.loginViewModel = loginViewModel;
        this.findRestaurantsViewModel = findRestaurantsViewModel;
    }

    @Override
    public void prepareSuccessView(LogoutOutputData response) {
        // Clear the home and profile state
        final HomeState homeState = homeViewModel.getState();
        homeState.setUsername("");
        this.homeViewModel.notifyStateChanged();

        final ProfileState profileState = profileViewModel.getState();
        profileState.setUsername("");
        this.profileViewModel.notifyStateChanged();

        final AccountSettingsState accountSettingsState = accountSettingsViewModel.getState();
        accountSettingsState.setUsername("");
        this.accountSettingsViewModel.notifyStateChanged();

        final LoginState loginState = loginViewModel.getState();
        loginState.setUsername("");
        loginState.setPassword("");
        this.loginViewModel.notifyStateChanged();

        this.viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();

        // Clear the previous user's Find Restaurants address and results
        findRestaurantsViewModel.reset();
    }
}