package adapters.signup;

import adapters.ViewManagerModel;
import adapters.login.LoginState;
import adapters.login.LoginViewModel;
import uses.signup.SignupOutputBoundary;
import uses.signup.SignupOutputData;

public class SignupPresenter implements SignupOutputBoundary {
    private final SignupViewModel signupViewModel;
    private final LoginViewModel loginViewModel;
    private final ViewManagerModel viewManagerModel;

    public SignupPresenter(SignupViewModel SignupViewModel, LoginViewModel LoginViewModel,
                           ViewManagerModel ViewManagerModel) {
        this.signupViewModel = SignupViewModel;
        this.loginViewModel = LoginViewModel;
        this.viewManagerModel = ViewManagerModel;
    }

    public ViewManagerModel getViewManagerModel() {
        return viewManagerModel;
    }

    @Override
    public void prepareSuccessView(SignupOutputData outputData) {
        LoginState loginState = loginViewModel.getState();
        loginState.setUsername(outputData.getUsername());
        loginViewModel.firePropertyChanged();

        viewManagerModel.setActiveView(loginViewModel.getViewName());
        viewManagerModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        SignupState signupState = signupViewModel.getState();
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
        signupViewModel.firePropertyChanged();
    }
}