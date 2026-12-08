package interface_adapter.logout;

import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import use_case.logout.LogoutOutputBoundary;
import use_case.logout.LogoutOutputData;

/**
 * Clears the signed-in screen and returns to login, remembering only the username.
 */
public class LogoutPresenter implements LogoutOutputBoundary {
    private final ViewManagerModel views;
    private final LoggedInViewModel loggedIn;
    private final LoginViewModel login;

    public LogoutPresenter(ViewManagerModel views, LoggedInViewModel loggedIn, LoginViewModel login) {
        this.views = views;
        this.loggedIn = loggedIn;
        this.login = login;
    }

    @Override
    public void prepareSuccessView(LogoutOutputData output) {
        loggedIn.setState(new LoggedInState());
        loggedIn.notifyStateChanged();
        LoginState state = new LoginState();
        state.setUsername(output.getUsername());
        login.setState(state);
        login.notifyStateChanged();
        views.setState(LoginViewModel.VIEW_NAME);
        views.notifyViewChanged();
    }
}
