package adapters.signup;

import adapters.ViewManagerModel;
import adapters.login.LoginState;
import adapters.login.LoginViewModel;
import uses.signup.SignupOutputBoundary;
import uses.signup.SignupOutputData;

public class SignupPresenter implements SignupOutputBoundary {
    private final SignupViewModel signupViewModel;
    private final ViewManagerModel viewManagerModel;
    private final String nextViewName;

    public SignupPresenter(SignupViewModel signupViewModel, ViewManagerModel viewManagerModel,
                           String nextViewName) {
        this.signupViewModel = signupViewModel;
        this.viewManagerModel = viewManagerModel;
        this.nextViewName = nextViewName;
    }

    @Override
    public void prepareSuccessView(SignupOutputData outputData) {
        viewManagerModel.setActiveView(nextViewName);
        viewManagerModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        // A new state, so that errors from earlier attempts are not shown again.
        SignupState signupState = new SignupState();
        if (errorMessage.contains("Username")) {
            signupState.setUsernameError(errorMessage);
        }
        else if (errorMessage.contains("Passwords")) {
            signupState.setRepeatPasswordError(errorMessage);
        }
        else if (errorMessage.contains("Password")) {
            signupState.setPasswordError(errorMessage);
        }
        else {
            // General failures reuse the username error so the view still shows them.
            signupState.setUsernameError(errorMessage);
        }
        signupViewModel.setState(signupState);
        signupViewModel.firePropertyChanged();
    }
}