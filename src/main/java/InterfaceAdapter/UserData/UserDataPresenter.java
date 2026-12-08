package InterfaceAdapter.UserData;

import InterfaceAdapter.ViewManagerModel;
import UseCases.EditUserProfile.EditUserProfileOutputBoundary;
import UseCases.EditUserProfile.EditUserProfileOutputData;
import UseCases.ViewUserData.ViewUserDataOutputBoundary;
import UseCases.ViewUserData.ViewUserDataOutputData;

public class UserDataPresenter implements ViewUserDataOutputBoundary, EditUserProfileOutputBoundary {
    private final UserDataViewModel userDataViewModel;
    private final ViewManagerModel viewManagerModel;

    public UserDataPresenter(UserDataViewModel userDataViewModel, ViewManagerModel viewManagerModel) {
        this.userDataViewModel = userDataViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(ViewUserDataOutputData outputData) {
        UserDataState state = userDataViewModel.getState();
        state.setFirstName(outputData.getFirstName());
        state.setLastName(outputData.getLastName());
        state.setAge(outputData.getAge());
        state.setGender(outputData.getGender());
        state.setOccupation(outputData.getOccupation());
        state.setBiography(outputData.getBiography());
        state.setContactUrl(outputData.getContactUrl());
        state.setProfilePictureUrl(outputData.getProfilePictureUrl());
        state.setEditable(outputData.getEditable());
        state.setOrganizationName(outputData.getOrganizationName());
        state.setDepartmentNames(outputData.getDepartmentNames());
        state.setWorkHabit(outputData.getWorkHabit());
        state.setFavDrink(outputData.getFavDrink());
        state.setEveningHabit(outputData.getEveningHabit());
        state.setFavConvo(outputData.getFavConvo());
        state.setFavDestination(outputData.getFavDestination());
        state.setSleepHabit(outputData.getSleepHabit());
        state.setMilkCereal(outputData.getMilkCereal());
        state.setErrorMessage(null);
        state.setSaveSuccessful(false);
        userDataViewModel.notifyStateChanged();
        switchToProfileView();
    }

    @Override
    public void prepareSuccessView(EditUserProfileOutputData outputData) {
        UserDataState state = userDataViewModel.getState();
        state.setFirstName(outputData.getFirstName());
        state.setLastName(outputData.getLastName());
        state.setAge(outputData.getAge());
        state.setGender(outputData.getGender());
        state.setOccupation(outputData.getOccupation());
        state.setBiography(outputData.getBiography());
        state.setContactUrl(outputData.getContactUrl());
        state.setProfilePictureUrl(outputData.getProfilePictureUrl());
        state.setErrorMessage(null);
        state.setSaveSuccessful(true);
        userDataViewModel.notifyStateChanged();
        switchToProfileView();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        UserDataState state = userDataViewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setSaveSuccessful(false);
        userDataViewModel.notifyStateChanged();
        switchToProfileView();
    }

    @Override
    public void switchToProfileView() {
        viewManagerModel.setState(UserDataViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
