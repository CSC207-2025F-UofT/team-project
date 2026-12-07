package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.StudentLoggedInState;
import interface_adapter.logged_in.StudentLoggedInViewModel;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;
import interface_adapter.signup.SignupViewModel;

/**
 * The Presenter for the Login Use Case.
 */
public class LoginPresenter implements LoginOutputBoundary {

    private final LoginViewModel loginViewModel;
    private final StudentLoggedInViewModel studentLoggedInViewModel;
    private final ViewManagerModel viewManagerModel;

    public LoginPresenter(ViewManagerModel viewManagerModel,
                          StudentLoggedInViewModel studentLoggedInViewModel,
                          LoginViewModel loginViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.studentLoggedInViewModel = studentLoggedInViewModel;
        this.loginViewModel = loginViewModel;
    }

    @Override
    public void prepareSuccessView(LoginOutputData response) {
        // On success, update the loggedInViewModel's state
        final StudentLoggedInState studentLoggedInState = studentLoggedInViewModel.getState();
        studentLoggedInState.setUsername(response.getUsername());
        this.studentLoggedInViewModel.notifyStateChanged();

        // and clear everything from the LoginViewModel's state
        this.loginViewModel.setState(new LoginState());
        this.loginViewModel.notifyStateChanged();

        // switch to the logged in view
        this.viewManagerModel.setState(StudentLoggedInViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setLoginError(error);
        loginViewModel.notifyStateChanged();
    }

    @Override
    public void switchToSignupView() {
        this.viewManagerModel.setState(SignupViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }
}
