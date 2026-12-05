package interface_adapter.account_settings;

import static org.junit.jupiter.api.Assertions.*;

import interface_adapter.ViewManagerModel;
import interface_adapter.home.HomeViewModel;
import interface_adapter.login.LoginViewModel;
import interface_adapter.profile.ProfileViewModel;
import org.junit.jupiter.api.Test;
import use_case.delete_account.DeleteAccountOutputData;

/**
 * Tests for DeleteAccountPresenter: the confirmation, clearing every screen, and going to Log In.
 */
class DeleteAccountPresenterTest {

    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final HomeViewModel homeViewModel = new HomeViewModel();
    private final ProfileViewModel profileViewModel = new ProfileViewModel();
    private final AccountSettingsViewModel accountSettingsViewModel =
            new AccountSettingsViewModel();
    private final LoginViewModel loginViewModel = new LoginViewModel();
    private final DeleteAccountPresenter presenter =
            new DeleteAccountPresenter(
                    viewManagerModel,
                    homeViewModel,
                    profileViewModel,
                    accountSettingsViewModel,
                    loginViewModel);

    DeleteAccountPresenterTest() {
        homeViewModel.getState().setUsername("arnab");
        profileViewModel.getState().setUsername("arnab");
        accountSettingsViewModel.getState().setUsername("arnab");
        viewManagerModel.setState(AccountSettingsViewModel.VIEW_NAME);
    }

    @Test
    void confirmAsksTheViewForAFinalConfirmation() {
        presenter.prepareConfirmView();

        assertTrue(accountSettingsViewModel.getState().isConfirmDelete());
        assertEquals(AccountSettingsViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
    }

    @Test
    void successShowsMessageAndGoesToLogIn() {
        presenter.prepareSuccessView(new DeleteAccountOutputData("arnab"));

        assertEquals("Account deleted.", accountSettingsViewModel.getState().getSuccessMessage());
        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
    }

    @Test
    void successClearsEveryScreen() {
        loginViewModel.getState().setUsername("arnab");
        loginViewModel.getState().setPassword("pw");

        presenter.prepareSuccessView(new DeleteAccountOutputData("arnab"));

        assertEquals("", homeViewModel.getState().getUsername());
        assertEquals("", profileViewModel.getState().getUsername());
        assertEquals("", accountSettingsViewModel.getState().getUsername());
        assertEquals("", loginViewModel.getState().getUsername());
        assertEquals("", loginViewModel.getState().getPassword());
    }

    @Test
    void failShowsErrorAndStaysOnAccountSettings() {
        presenter.prepareFailView("Incorrect username or password.");

        assertEquals(
                "Incorrect username or password.", accountSettingsViewModel.getState().getError());
        assertEquals("arnab", accountSettingsViewModel.getState().getUsername());
        assertEquals(AccountSettingsViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
    }
}
