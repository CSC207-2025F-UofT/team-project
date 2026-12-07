
package interface_adapter.Logout;

import interface_adapter.ViewManagerModel;
import interface_adapter.LoggedIn.LoggedInState;
import interface_adapter.LoggedIn.LoggedInViewModel;
import interface_adapter.Login.LoginState;
import interface_adapter.Login.LoginViewModel;
import use_case.Logout.LogoutOutputBoundary;
import use_case.Logout.LogoutOutputData;

/**
 * Clears logged-in view state and returns the application to login.
 */
public class LogoutPresenter implements LogoutOutputBoundary {

    /**
     * The view model for the logged-in user.
     */
    private LoggedInViewModel loggedInViewModel;

    /**
     * The model responsible for application navigation.
     */
    private ViewManagerModel viewManagerModel;

    /**
     * The view model for the login form.
     */
    private LoginViewModel loginViewModel;

    /**
     * Creates a LogoutPresenter with the required dependencies.
     *
     * @param managerModel the model for application navigation
     * @param loggedInModel the view model for the logged-in user
     * @param loginModel the view model for the login form
     */
    public LogoutPresenter(final ViewManagerModel managerModel,
                           final LoggedInViewModel loggedInModel,
                           final LoginViewModel loginModel) {
        this.viewManagerModel = managerModel;
        this.loggedInViewModel = loggedInModel;
        this.loginViewModel = loginModel;
    }

    /**
     * Updates view state to reflect a successful Logout request.
     *
     * @param response the successful use case response
     */
    @Override
    public void prepareSuccessView(final LogoutOutputData response) {
        final LoggedInState loggedInState = loggedInViewModel.getState();
        loggedInState.setUsername("");
        loggedInViewModel.notifyStateChanged();

        final LoginState loginState = loginViewModel.getState();
        loginState.setUsername(response.getUsername());
        loginViewModel.notifyStateChanged();

        this.viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }
}
