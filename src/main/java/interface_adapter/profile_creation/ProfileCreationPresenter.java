package interface_adapter.profile_creation;

import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.StudentLoggedInViewModel;
import interface_adapter.logged_in.TutorLoggedInState;
import interface_adapter.logged_in.TutorLoggedInViewModel;
import use_case.profile_creation.ProfileOutputBoundary;
import use_case.profile_creation.ProfileOutputData;

public class ProfileCreationPresenter implements ProfileOutputBoundary {
    private final ViewManagerModel viewManagerModel;
    private final ProfileCreationViewModel profileCreationViewModel;
    private final StudentLoggedInViewModel studentLoggedInViewModel;
    private final TutorLoggedInViewModel tutorLoggedInViewModel;

    public ProfileCreationPresenter(ViewManagerModel viewManagerModel, ProfileCreationViewModel profileCreationViewModel, StudentLoggedInViewModel studentLoggedInViewModel, TutorLoggedInViewModel tutorLoggedInViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.profileCreationViewModel = profileCreationViewModel;
        this.studentLoggedInViewModel = studentLoggedInViewModel;
        this.tutorLoggedInViewModel = tutorLoggedInViewModel;
    }

    // constructor assigns all four

    @Override
    public void prepareSuccessView(ProfileOutputData outputData) {
        final TutorLoggedInState state = tutorLoggedInViewModel.getState();
        state.setName(outputData.getName());
        state.setProgram(outputData.getProgram());
        state.setYear(outputData.getYear());
        state.setRate(outputData.getRate());
        state.setCourses(outputData.getCourses());
        state.setDescription(outputData.getDescription());
        state.setContact(outputData.getContact());
        tutorLoggedInViewModel.notifyStateChanged();

        viewManagerModel.setState(tutorLoggedInViewModel.getViewName());
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ProfileCreationState state = profileCreationViewModel.getState();
        state.setError(errorMessage);
        profileCreationViewModel.notifyStateChanged();
    }

    @Override
    public void switchToStudentLoggedInView() {
        viewManagerModel.setState(studentLoggedInViewModel.getViewName());
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void switchToTutorLoggedInView() {
        viewManagerModel.setState(tutorLoggedInViewModel.getViewName());
        viewManagerModel.notifyViewChanged();
    }
}
