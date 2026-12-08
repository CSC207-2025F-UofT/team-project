package InterfaceAdapter.EditUserProfile;

import UseCases.EditUserProfile.EditUserProfileOutputBoundary;
import UseCases.EditUserProfile.EditUserProfileOutputData;

public class EditUserProfilePresenter implements EditUserProfileOutputBoundary {
    private final EditUserProfileViewModel viewModel;

    public EditUserProfilePresenter(EditUserProfileViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(EditUserProfileOutputData outputData) {
        EditUserProfileState state = viewModel.getState();
        state.setFirstName(outputData.getFirstName());
        state.setLastName(outputData.getLastName());
        state.setAge(outputData.getAge());
        state.setGender(outputData.getGender());
        state.setOccupation(outputData.getOccupation());
        state.setBiography(outputData.getBiography());
        state.setContactUrl(outputData.getContactUrl());
        state.setProfilePictureUrl(outputData.getProfilePictureUrl());
        state.setErrorMessage(null);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.getState().setErrorMessage(errorMessage);
        viewModel.notifyStateChanged();
    }

    @Override
    public void switchToProfileView() {
        viewModel.getState().setNextViewName(EditUserProfileViewModel.PROFILE_VIEW_NAME);
        viewModel.notifyStateChanged();
    }
}
