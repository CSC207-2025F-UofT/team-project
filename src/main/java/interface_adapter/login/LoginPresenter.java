package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;
import interface_adapter.signup.SignupViewModel;

public class LoginPresenter implements LoginOutputBoundary {

    private final LoginViewModel loginViewModel;
    private final LoggedInViewModel loggedInViewModel;
    private final ViewManagerModel viewManagerModel;

    public LoginPresenter(LoginViewModel loginViewModel,
                          LoggedInViewModel loggedInViewModel,
                          ViewManagerModel viewManagerModel) {
        this.loginViewModel = loginViewModel;
        this.loggedInViewModel = loggedInViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        LoggedInState loggedInState = new LoggedInState();
        loggedInState.setUsername(outputData.getUsername());
        loggedInViewModel.setState(loggedInState);
        loggedInViewModel.fireStateChanged();

        loginViewModel.setState(new LoginState());
        loginViewModel.fireStateChanged();

        viewManagerModel.setActiveView(LoggedInViewModel.VIEW_NAME);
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