package interface_adapter.Logout;

import interface_adapter.ViewManagerModel;
import interface_adapter.LoggedIn.LoggedInState;
import interface_adapter.LoggedIn.LoggedInViewModel;
import interface_adapter.Login.LoginState;
import interface_adapter.Login.LoginViewModel;
import user_case.Logout.LogoutOutputBoundary;
import user_case.Logout.LogoutOutputData;

/**
 * Clears logged-in view state and returns the application to login
 */
public class LogoutPresenter implements LogoutOutputBoundary {
        private LoggedInViewModel loggedInViewModel;
        private ViewManagerModel viewManagerModel;
        private LoginViewModel loginViewModel;

    /**
     * Creates a LogoutPresenter with the dependencies required for its operation
     *
     * @param viewManagerModel the model responsible for application navigation
     * @param loggedInViewModel the view model for the logged-in user
     * @param loginViewModel the view model for the login form
     */
        public LogoutPresenter(ViewManagerModel viewManagerModel,
                               LoggedInViewModel loggedInViewModel,
                               LoginViewModel loginViewModel) {
            this.viewManagerModel = viewManagerModel;
            this.loggedInViewModel = loggedInViewModel;
            this.loginViewModel = loginViewModel;
        }

    /**
     * Updates view state to reflect a successful Logout request
     * @param response the successful use case response
     */
    @Override
        public void prepareSuccessView(LogoutOutputData response) {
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
