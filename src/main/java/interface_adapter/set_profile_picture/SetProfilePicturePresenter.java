package interface_adapter.set_profile_picture;

import use_case.set_profile_picture.SetProfilePictureOutputBoundary;
import use_case.set_profile_picture.SetProfilePictureOutputData;

/** Reports the new picture, or why it couldn't be changed. */
public class SetProfilePicturePresenter implements SetProfilePictureOutputBoundary {
    private final SetProfilePictureViewModel viewModel;

    public SetProfilePicturePresenter(SetProfilePictureViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SetProfilePictureOutputData outputData) {
        SetProfilePictureState state = viewModel.getState();
        state.setProfilePicturePath(outputData.getProfilePicturePath());
        state.setErrorMessage(null);
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.getState().setErrorMessage(errorMessage);
        viewModel.firePropertyChanged();
    }
}