package interface_adapter.signup;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import use_case.signup.SignupOutputBoundary;
import use_case.signup.SignupOutputData;

public class SignupPresenter implements SignupOutputBoundary {
    private final SignupViewModel signupViewModel;
    private final LoginViewModel loginViewModel;
    private final ViewManagerModel viewManagerModel;

    public SignupPresenter(SignupViewModel signupViewModel,
                           LoginViewModel loginViewModel,
                           ViewManagerModel viewManagerModel) {
        this.signupViewModel = signupViewModel;
        this.loginViewModel = loginViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(SignupOutputData outputData) {
        LoginState loginState = loginViewModel.getState();
        loginState.setUsername(outputData.getUsername());
        loginState.setPassword("");
        loginState.setLoginError(null);
        loginViewModel.fireStateChanged();

        signupViewModel.setState(new SignupState()); // clear the form
        signupViewModel.fireStateChanged();

        viewManagerModel.setActiveView(LoginViewModel.VIEW_NAME);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        SignupState state = signupViewModel.getState();
        state.setPassword("");
        state.setRepeatPassword("");
        state.setSignupError(errorMessage);
        signupViewModel.fireStateChanged();
    }

    @Override
    public void switchToLoginView() {
        viewManagerModel.setActiveView(LoginViewModel.VIEW_NAME);
    }
}