package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;
import interface_adapter.signup.SignupViewModel;

public class LoginPresenter implements LoginOutputBoundary {
    // Move this into a LoggedInViewModel once we build the logout side.
    private static final String LOGGED_IN_VIEW = "logged in";

    private final LoginViewModel loginViewModel;
    private final ViewManagerModel viewManagerModel;

    public LoginPresenter(LoginViewModel loginViewModel,
                          ViewManagerModel viewManagerModel) {
        this.loginViewModel = loginViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        LoginState state = loginViewModel.getState();
        state.setUsername(outputData.getUsername());
        state.setPassword("");
        state.setLoginError(null);
        loginViewModel.setState(state);
        loginViewModel.fireStateChanged();

        viewManagerModel.setActiveView(LOGGED_IN_VIEW);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        LoginState state = loginViewModel.getState();
        state.setPassword("");
        state.setLoginError(errorMessage);
        loginViewModel.setState(state);
        loginViewModel.fireStateChanged();
    }

    @Override
    public void switchToSignupView() {
        viewManagerModel.setActiveView(SignupViewModel.VIEW_NAME);
    }
}