package adapters.login;

import adapters.ViewManagerModel;
import adapters.taskbar.TaskbarState;
import adapters.taskbar.TaskbarViewModel;
import uses.login.LoginOutputBoundary;
import uses.login.LoginOutputData;

/**
 * Presenter for the log-in use case, which checks a username and password and starts the user's
 * session: turns its results into view state.
 */
public class LoginPresenter implements LoginOutputBoundary {
    private final LoginViewModel loginViewModel;
    private final ViewManagerModel viewManagerModel;
    private final TaskbarViewModel taskbarViewModel;
    private final String nextViewName;

    public LoginPresenter(LoginViewModel loginViewModel, ViewManagerModel viewManagerModel,
                          TaskbarViewModel taskbarViewModel, String nextViewName) {
        this.loginViewModel = loginViewModel;
        this.viewManagerModel = viewManagerModel;
        this.taskbarViewModel = taskbarViewModel;
        this.nextViewName = nextViewName;
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        // Tells the view that the request has finished.
        loginViewModel.setState(new LoginState());
        loginViewModel.firePropertyChanged();
        // The taskbar on the next page shows who is logged in.
        taskbarViewModel.setState(new TaskbarState(outputData.getUsername(), "", ""));
        taskbarViewModel.firePropertyChanged();
        viewManagerModel.setActiveView(nextViewName);
        viewManagerModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error) {
        // A new state, so that errors from earlier attempts are not shown again.
        LoginState loginState = new LoginState();
        loginState.setUsernameError(error);
        loginViewModel.setState(loginState);
        loginViewModel.firePropertyChanged();
    }
}
