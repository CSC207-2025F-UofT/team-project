package interface_adapter.signup;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import use_case.signup.SignupOutputBoundary;
import use_case.signup.SignupOutputData;

public class SignupPresenter implements SignupOutputBoundary {
    private final ViewManagerModel views;
    private final SignupViewModel signup;
    private final LoginViewModel login;

    public SignupPresenter(ViewManagerModel views, SignupViewModel signup, LoginViewModel login) {
        this.views = views;
        this.signup = signup;
        this.login = login;
    }

    @Override
    public void prepareSuccessView(SignupOutputData output) {
        signup.setState(new SignupState());
        signup.notifyStateChanged();
        LoginState state = new LoginState();
        state.setUsername(output.getUsername());
        login.setState(state);
        login.notifyStateChanged();
        showLogin();
    }

    @Override
    public void prepareFailView(String error) {
        SignupState state = signup.getState();
        state.setPassword("");
        state.setRepeatPassword("");
        state.setUsernameError(error);
        signup.notifyStateChanged();
    }

    @Override
    public void switchToLoginView() {
        signup.setState(new SignupState());
        signup.notifyStateChanged();
        login.setState(new LoginState());
        login.notifyStateChanged();
        showLogin();
    }

    private void showLogin() {
        views.setState(LoginViewModel.VIEW_NAME);
        views.notifyViewChanged();
    }
}
