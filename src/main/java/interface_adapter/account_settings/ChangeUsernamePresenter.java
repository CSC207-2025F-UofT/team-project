package interface_adapter.account_settings;

import interface_adapter.ViewManagerModel;
import interface_adapter.home.HomeState;
import interface_adapter.home.HomeViewModel;
import interface_adapter.profile.ProfileState;
import interface_adapter.profile.ProfileViewModel;
import use_case.change_username.ChangeUsernameOutputBoundary;
import use_case.change_username.ChangeUsernameOutputData;

/**
 * The Presenter for the Change Username Use Case.
 */
public class ChangeUsernamePresenter implements ChangeUsernameOutputBoundary {

    private final ViewManagerModel viewManagerModel;
    private final HomeViewModel homeViewModel;
    private final ProfileViewModel profileViewModel;
    private final AccountSettingsViewModel accountSettingsViewModel;

    /**
     * Creates the presenter for the Change Username use case.
     *
     * @param viewManagerModel switches which screen is shown
     * @param homeViewModel the Home screen's view model
     * @param profileViewModel the Profile screen's view model
     * @param accountSettingsViewModel the Account Settings screen's view model
     */
    public ChangeUsernamePresenter(ViewManagerModel viewManagerModel,
                                   HomeViewModel homeViewModel,
                                   ProfileViewModel profileViewModel,
                                   AccountSettingsViewModel accountSettingsViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.homeViewModel = homeViewModel;
        this.profileViewModel = profileViewModel;
        this.accountSettingsViewModel = accountSettingsViewModel;
    }

    @Override
    public void prepareSuccessView(ChangeUsernameOutputData outputData) {
        final String newUsername = outputData.getNewUsername();

        // show the new username on Home and Profile
        final HomeState homeState = homeViewModel.getState();
        homeState.setUsername(newUsername);
        homeViewModel.notifyStateChanged();

        final ProfileState profileState = profileViewModel.getState();
        profileState.setUsername(newUsername);
        profileViewModel.notifyStateChanged();

        // update Account Settings and show the success popup
        final AccountSettingsState state = accountSettingsViewModel.getState();
        state.setUsername(newUsername);
        state.setError(null);
        state.setSuccessMessage("Username changed.");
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