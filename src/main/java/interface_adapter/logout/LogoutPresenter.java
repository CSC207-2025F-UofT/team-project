package interface_adapter.logout;

import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.StudentLoggedInViewModel;
import interface_adapter.logged_in.TutorLoggedInViewModel;
import interface_adapter.logged_in.TutorLoggedInState;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import use_case.logout.LogoutOutputBoundary;
import use_case.logout.LogoutOutputData;
import interface_adapter.logged_in.StudentLoggedInState;

/**
 * The Presenter for the Logout Use Case.
 */
public class LogoutPresenter implements LogoutOutputBoundary {

    private StudentLoggedInViewModel studentLoggedInViewModel;
    private TutorLoggedInViewModel tutorLoggedInViewModel;
    private ViewManagerModel viewManagerModel;
    private LoginViewModel loginViewModel;

    public LogoutPresenter(ViewManagerModel viewManagerModel,
                           StudentLoggedInViewModel studentLoggedInViewModel,
                           TutorLoggedInViewModel tutorLoggedInViewModel,
                           LoginViewModel loginViewModel) {
        this.studentLoggedInViewModel = studentLoggedInViewModel;
        this.viewManagerModel = viewManagerModel;
        this.tutorLoggedInViewModel = tutorLoggedInViewModel;
        this.loginViewModel = loginViewModel;
    }

    @Override
    public void prepareSuccessView(LogoutOutputData response) {
        final StudentLoggedInState studentLoggedInState = studentLoggedInViewModel.getState();
        studentLoggedInState.setUsername("");
        studentLoggedInViewModel.notifyStateChanged();

        tutorLoggedInViewModel.setState(new TutorLoggedInState());
        tutorLoggedInViewModel.notifyStateChanged();

        final LoginState loginState = loginViewModel.getState();
        loginState.setUsername(response.getUsername());
        loginState.setPassword("");
        loginState.setLoginError(null);
        loginViewModel.notifyStateChanged();

        this.viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }
}
