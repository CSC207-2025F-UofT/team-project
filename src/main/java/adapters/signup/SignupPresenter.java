package adapters.signup;

import adapters.ViewManagerModel;
import adapters.taskbar.TaskbarState;
import adapters.taskbar.TaskbarViewModel;
import uses.signup.SignupOutputBoundary;
import uses.signup.SignupOutputData;

/**
 * Presenter for the sign-up use case, which validates a new account, saves it and logs the user in:
 * turns its results into view state.
 */
public class SignupPresenter implements SignupOutputBoundary {
    private final SignupViewModel signupViewModel;
    private final ViewManagerModel viewManagerModel;
    private final TaskbarViewModel taskbarViewModel;
    private final String nextViewName;

    public SignupPresenter(SignupViewModel signupViewModel, ViewManagerModel viewManagerModel,
                           TaskbarViewModel taskbarViewModel, String nextViewName) {
        this.signupViewModel = signupViewModel;
        this.viewManagerModel = viewManagerModel;
        this.taskbarViewModel = taskbarViewModel;
        this.nextViewName = nextViewName;
    }

    @Override
    public void prepareSuccessView(SignupOutputData outputData) {
        // Tells the view that the request has finished.
        signupViewModel.setState(new SignupState());
        signupViewModel.firePropertyChanged();
        // The taskbar on the next page shows who is logged in.
        taskbarViewModel.setState(new TaskbarState(outputData.getUsername(), "", ""));
        taskbarViewModel.firePropertyChanged();
        viewManagerModel.setActiveView(nextViewName);
        viewManagerModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        // A new state, so that errors from earlier attempts are not shown again.
        SignupState signupState = new SignupState();
        if (errorMessage.contains("Username")) {
            signupState.setUsernameError(errorMessage);
        } else if (errorMessage.contains("Passwords")) {
            signupState.setRepeatPasswordError(errorMessage);
        } else if (errorMessage.contains("Password")) {
            signupState.setPasswordError(errorMessage);
        } else {
            // General failures reuse the username error so the view still shows them.
            signupState.setUsernameError(errorMessage);
        }
        signupViewModel.setState(signupState);
        signupViewModel.firePropertyChanged();
    }
}
