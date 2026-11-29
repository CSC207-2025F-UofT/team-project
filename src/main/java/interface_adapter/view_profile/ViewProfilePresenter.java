package interface_adapter.view_profile;

import entity.User;
import use_case.view_profile.ViewProfileOutputBoundary;
import use_case.view_profile.ViewProfileOutputData;

/** Turns the loaded profile into what the profile card shows. */
public class ViewProfilePresenter implements ViewProfileOutputBoundary {
    private final ViewProfileViewModel viewModel;

    public ViewProfilePresenter(ViewProfileViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ViewProfileOutputData outputData) {
        ViewProfileState state = viewModel.getState();
        state.setUsername(outputData.getUsername());
        state.setProfilePicturePath(outputData.getProfilePicturePath());
        state.setLevel(outputData.getLevel());
        // The XP bar shows progress inside the current level, e.g. "40/300 XP".
        state.setExpPerLevel(User.EXP_PER_LEVEL);
        state.setExpIntoLevel(User.EXP_PER_LEVEL - outputData.getExpToNextLevel());
        state.setErrorMessage(null);
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.getState().setErrorMessage(errorMessage);
        viewModel.firePropertyChanged();
    }
}