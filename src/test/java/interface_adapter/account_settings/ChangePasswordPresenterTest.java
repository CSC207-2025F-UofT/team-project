package interface_adapter.account_settings;

import static org.junit.jupiter.api.Assertions.*;

import interface_adapter.ViewManagerModel;
import interface_adapter.profile.ProfileViewModel;
import org.junit.jupiter.api.Test;
import use_case.change_password.ChangePasswordOutputData;

/** Tests for ChangePasswordPresenter: the popup message and which screen is shown. */
class ChangePasswordPresenterTest {

    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final AccountSettingsViewModel accountSettingsViewModel =
            new AccountSettingsViewModel();
    private final ChangePasswordPresenter presenter =
            new ChangePasswordPresenter(viewManagerModel, accountSettingsViewModel);

    @Test
    void successShowsMessageAndGoesBackToProfile() {
        accountSettingsViewModel.getState().setError("old error");

        presenter.prepareSuccessView(new ChangePasswordOutputData("arnab"));

        assertEquals("Password changed.", accountSettingsViewModel.getState().getSuccessMessage());
        assertNull(accountSettingsViewModel.getState().getError());
        assertEquals(ProfileViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
    }

    @Test
    void failShowsErrorAndStaysOnAccountSettings() {
        viewManagerModel.setState(AccountSettingsViewModel.VIEW_NAME);

        presenter.prepareFailView("Incorrect current password.");

        assertEquals("Incorrect current password.", accountSettingsViewModel.getState().getError());
        assertNull(accountSettingsViewModel.getState().getSuccessMessage());
        assertEquals(AccountSettingsViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
    }
}
