package interface_adapter.logged_in;

import interface_adapter.ViewManagerModel;
import interface_adapter.profile_creation.ProfileCreationState;
import interface_adapter.profile_creation.ProfileCreationViewModel;
import use_case.logged_in.LoggedInOutputBoundary;
import use_case.profile_creation.ProfileOutputData;

import java.util.ArrayList;

public class LoggedInPresenter implements LoggedInOutputBoundary {
    private final ViewManagerModel viewManagerModel;
    private final ProfileCreationViewModel profileCreationViewModel;
    private final TutorLoggedInViewModel tutorLoggedInViewModel;

    public LoggedInPresenter(ViewManagerModel viewManagerModel,
                                    ProfileCreationViewModel profileCreationViewModel, TutorLoggedInViewModel tutorLoggedInViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.profileCreationViewModel = profileCreationViewModel;
        this.tutorLoggedInViewModel = tutorLoggedInViewModel;
    }

    @Override
    public void switchToProfileCreationView() {
        viewManagerModel.setState(profileCreationViewModel.getViewName());
        viewManagerModel.notifyViewChanged();
    }

    public void switchToEditProfileView() {
        final TutorLoggedInState tutorLoggedInViewModelState = tutorLoggedInViewModel.getState();
        final ProfileCreationState form = profileCreationViewModel.getState();

        // pre-fill the form with the tutor's current profile
        form.setName(tutorLoggedInViewModelState.getName());
        form.setProgram(tutorLoggedInViewModelState.getProgram());
        form.setYear(String.valueOf(tutorLoggedInViewModelState.getYear()));
        form.setRate(tutorLoggedInViewModelState.getRate());
        form.setCourses(new ArrayList<>(tutorLoggedInViewModelState.getCourses()));
        form.setDescription(tutorLoggedInViewModelState.getDescription());
        form.setContact(tutorLoggedInViewModelState.getContact());
        form.setError("");
        form.setEditing(true);
        form.setPrefill(true);
        profileCreationViewModel.notifyStateChanged();

        viewManagerModel.setState(profileCreationViewModel.getViewName());
        viewManagerModel.notifyViewChanged();
    }

    public void prepareSuccessView(ProfileOutputData outputData) {
        // 1. fill the tutor home's state (the profile popup reads from this)
        final TutorLoggedInState state = tutorLoggedInViewModel.getState();
        state.setName(outputData.getName());
        state.setProgram(outputData.getProgram());
        state.setYear(outputData.getYear());
        state.setRate(outputData.getRate());
        state.setRating(outputData.getRating());
        state.setCourses(outputData.getCourses());
        state.setDescription(outputData.getDescription());
        state.setContact(outputData.getContact());
        tutorLoggedInViewModel.notifyStateChanged();

        // 2. reset the form so the next visit starts clean
        final ProfileCreationState form = profileCreationViewModel.getState();
        form.setError("");
        profileCreationViewModel.notifyStateChanged();

        // 3. switch to the tutor home
        viewManagerModel.setState(tutorLoggedInViewModel.getViewName());
        viewManagerModel.notifyViewChanged();

    }
}