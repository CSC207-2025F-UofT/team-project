package interface_adapter.logged_in;

import interface_adapter.ViewManagerModel;
import interface_adapter.profile_creation.ProfileCreationViewModel;
import use_case.logged_in.StudentLoggedInOutputBoundary;

public class StudentLoggedInPresenter implements StudentLoggedInOutputBoundary {
    private final ViewManagerModel viewManagerModel;
    private final ProfileCreationViewModel profileCreationViewModel;

    public StudentLoggedInPresenter(ViewManagerModel viewManagerModel,
                                    ProfileCreationViewModel profileCreationViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.profileCreationViewModel = profileCreationViewModel;
    }

    @Override
    public void switchToProfileCreationView() {
        viewManagerModel.setState(profileCreationViewModel.getViewName());
        viewManagerModel.notifyViewChanged();
    }
}