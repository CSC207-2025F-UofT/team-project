package interface_adapter.Login;

import interface_adapter.ViewManagerModel;
import interface_adapter.LoggedIn.LoggedInState;
import interface_adapter.Search.SearchBarViewModel;
import interface_adapter.LoggedIn.LoggedInViewModel;
import user_case.Login.LoginOutputBoundary;
import user_case.Login.LoginOutputData;

/**
 * Updates login state and navigates to search after successful login
 */

public class LoginPresenter implements LoginOutputBoundary {
    private final LoginViewModel loginViewModel;
    private final LoggedInViewModel loggedInViewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates a LoginPresenter with the dependencies required for its operation
     *
     * @param viewManagerModel the model responsible for application navigation
     * @param loggedInViewModel the view model for the logged-in user
     * @param loginViewModel the view model for the login form
     */
    public LoginPresenter(ViewManagerModel viewManagerModel,
                          LoggedInViewModel loggedInViewModel,
                          LoginViewModel loginViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.loggedInViewModel = loggedInViewModel;
        this.loginViewModel = loginViewModel;
    }

    /**
     * Updates view state to reflect a successful Login request
     * @param response the successful use case response
     */
    @Override
    public void prepareSuccessView(LoginOutputData response) {
        final LoggedInState loggedInState = loggedInViewModel.getState();
        loggedInState.setUsername(response.getUsername());
        this.loggedInViewModel.notifyStateChanged();

        this.loginViewModel.setState(new LoginState());
        this.loginViewModel.notifyStateChanged();

        this.viewManagerModel.setState(SearchBarViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }

    /**
     * Updates view state to display a failed Login request
     * @param error the message describing the failure
     */
    @Override
    public void prepareFailView(String error) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setLoginError(error);
        loginViewModel.notifyStateChanged();
    }
}