package interface_adapter.profile;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewNames;
import use_case.profile.ProfileOutputBoundary;
import use_case.profile.ProfileOutputData;

public class ProfilePresenter implements ProfileOutputBoundary {
    private final ProfileViewModel profileViewModel;
    private final ViewManagerModel viewManagerModel;

    public ProfilePresenter(ProfileViewModel profileViewModel, ViewManagerModel viewManagerModel){
        this.profileViewModel = profileViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(ProfileOutputData outputData){
        ProfileState state = profileViewModel.getState();

        updateState(state, outputData);
        state.setSuccess(true);
        state.setMessage("Profile Updated Successfully!");

        profileViewModel.setState(state);
        profileViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error){
        ProfileState state = profileViewModel.getState();

        state.setSuccess(false);
        state.setMessage(error);

        profileViewModel.setState(state);
        profileViewModel.firePropertyChanged();
    }

    @Override
    public void prepareProfileView(ProfileOutputData outputData){
        ProfileState state = new ProfileState();

        updateState(state, outputData);

        profileViewModel.setState(state);
        profileViewModel.firePropertyChanged();
    }

    @Override
    public void prepareLogoutView(){
        profileViewModel.setState(new ProfileState());
        profileViewModel.firePropertyChanged();
        viewManagerModel.setState(ViewNames.LOGIN);
        viewManagerModel.firePropertyChanged();
    }

    private void updateState(ProfileState state,
                             ProfileOutputData outputData) {

        state.setUsername(outputData.getUsername());
        state.setName(outputData.getName());
        state.setZipCode(outputData.getZipCode());
        state.setCountryCode(outputData.getCountryCode());
    }
}
