package interface_adapter.logout;

import static org.junit.jupiter.api.Assertions.*;

import interface_adapter.ViewManagerModel;
import interface_adapter.account_settings.AccountSettingsViewModel;
import interface_adapter.find_restaurants.FindRestaurantsViewModel;
import interface_adapter.home.HomeViewModel;
import interface_adapter.login.LoginViewModel;
import interface_adapter.profile.ProfileViewModel;
import org.junit.jupiter.api.Test;
import use_case.logout.LogoutOutputData;

/** Tests for LogoutPresenter: logging out clears every screen and returns to Log In. */
class LogoutPresenterTest {

    @Test
    void logoutClearsEveryScreenAndShowsLogIn() {
        final ViewManagerModel viewManagerModel = new ViewManagerModel();
        final HomeViewModel homeViewModel = new HomeViewModel();
        final ProfileViewModel profileViewModel = new ProfileViewModel();
        final AccountSettingsViewModel accountSettingsViewModel = new AccountSettingsViewModel();
        final LoginViewModel loginViewModel = new LoginViewModel();
        homeViewModel.getState().setUsername("arnab");
        profileViewModel.getState().setUsername("arnab");
        accountSettingsViewModel.getState().setUsername("arnab");
        loginViewModel.getState().setUsername("arnab");
        loginViewModel.getState().setPassword("pw");
        viewManagerModel.setState(HomeViewModel.VIEW_NAME);

        new LogoutPresenter(
                        viewManagerModel,
                        homeViewModel,
                        profileViewModel,
                        accountSettingsViewModel,
                        loginViewModel,
                        new FindRestaurantsViewModel())
                .prepareSuccessView(new LogoutOutputData("arnab", false));

        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
        assertEquals("", homeViewModel.getState().getUsername());
        assertEquals("", profileViewModel.getState().getUsername());
        assertEquals("", accountSettingsViewModel.getState().getUsername());
        assertEquals("", loginViewModel.getState().getUsername());
        assertEquals("", loginViewModel.getState().getPassword());
    }

    @Test
    void logoutClearsTheLastUsersRestaurantSearch() {
        final FindRestaurantsViewModel findRestaurantsViewModel = new FindRestaurantsViewModel();
        findRestaurantsViewModel.getState().setAddress("27 King's College Cir");

        new LogoutPresenter(
                        new ViewManagerModel(),
                        new HomeViewModel(),
                        new ProfileViewModel(),
                        new AccountSettingsViewModel(),
                        new LoginViewModel(),
                        findRestaurantsViewModel)
                .prepareSuccessView(new LogoutOutputData("arnab", false));

        assertEquals("", findRestaurantsViewModel.getState().getAddress());
    }
}
