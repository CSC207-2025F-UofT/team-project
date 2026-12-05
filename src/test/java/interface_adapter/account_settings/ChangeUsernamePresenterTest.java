package interface_adapter.account_settings;

import static org.junit.jupiter.api.Assertions.*;

import interface_adapter.ViewManagerModel;
import interface_adapter.home.HomeViewModel;
import interface_adapter.profile.ProfileViewModel;
import org.junit.jupiter.api.Test;
import use_case.change_username.ChangeUsernameOutputData;

/**
 * Tests for ChangeUsernamePresenter: the new name shows everywhere and the right screen is shown.
 */
class ChangeUsernamePresenterTest {

    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final HomeViewModel homeViewModel = new HomeViewModel();
    private final ProfileViewModel profileViewModel = new ProfileViewModel();
    private final AccountSettingsViewModel accountSettingsViewModel =
            new AccountSettingsViewModel();
    private final ChangeUsernamePresenter presenter =
            new ChangeUsernamePresenter(
                    viewManagerModel, homeViewModel, profileViewModel, accountSettingsViewModel);

    @Test
    void successShowsNewUsernameOnEveryScreen() {
        presenter.prepareSuccessView(new ChangeUsernameOutputData("arnab2"));

        assertEquals("arnab2", homeViewModel.getState().getUsername());
        assertEquals("arnab2", profileViewModel.getState().getUsername());
        assertEquals("arnab2", accountSettingsViewModel.getState().getUsername());
    }

    @Test
    void successShowsMessageAndGoesBackToProfile() {
        presenter.prepareSuccessView(new ChangeUsernameOutputData("arnab2"));

        assertEquals("Username changed.", accountSettingsViewModel.getState().getSuccessMessage());
        assertEquals(ProfileViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
    }

    @Test
    void failShowsErrorAndKeepsTheOldName() {
        accountSettingsViewModel.getState().setUsername("arnab");
        viewManagerModel.setState(AccountSettingsViewModel.VIEW_NAME);

        presenter.prepareFailView("Username is already taken.");

        assertEquals("Username is already taken.", accountSettingsViewModel.getState().getError());
        assertEquals("arnab", accountSettingsViewModel.getState().getUsername());
        assertEquals(AccountSettingsViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
    }
}
