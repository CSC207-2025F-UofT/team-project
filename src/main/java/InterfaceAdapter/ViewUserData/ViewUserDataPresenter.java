package InterfaceAdapter.ViewUserData;

import InterfaceAdapter.EditUserProfile.EditUserProfileState;
import InterfaceAdapter.EditUserProfile.EditUserProfileViewModel;
import UseCases.ViewUserData.ViewUserDataOutputBoundary;
import UseCases.ViewUserData.ViewUserDataOutputData;

public class ViewUserDataPresenter implements ViewUserDataOutputBoundary {
    private final EditUserProfileViewModel viewModel;

    public ViewUserDataPresenter(EditUserProfileViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ViewUserDataOutputData outputData) {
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
        // Implementation for fail view
    }
}
