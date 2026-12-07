
package interface_adapter.Login;

import interface_adapter.ViewManagerModel;
import interface_adapter.LoggedIn.LoggedInState;
import interface_adapter.search.SearchBarViewModel;
import interface_adapter.LoggedIn.LoggedInViewModel;
import use_case.Login.LoginOutputBoundary;
import use_case.Login.LoginOutputData;

/**
 * Updates login state and navigates to search after successful login.
 */
public class LoginPresenter implements LoginOutputBoundary {

    /**
     * The view model for the login form.
     */
    private final LoginViewModel loginViewModel;

    /**
     * The view model for the logged-in user.
     */
    private final LoggedInViewModel loggedInViewModel;

    /**
     * The model responsible for application navigation.
     */
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates a LoginPresenter with the required dependencies.
     *
     * @param managerModel the model responsible for application navigation
     * @param loggedInModel the view model for the logged-in user
     * @param loginModel the view model for the login form
     */
    public LoginPresenter(final ViewManagerModel managerModel,
                          final LoggedInViewModel loggedInModel,
                          final LoginViewModel loginModel) {
        this.viewManagerModel = managerModel;
        this.loggedInViewModel = loggedInModel;
        this.loginViewModel = loginModel;
    }

    /**
     * Updates view state to reflect a successful Login request.
     *
     * @param response the successful use case response
     */
    @Override
    public void prepareSuccessView(final LoginOutputData response) {
        final LoggedInState loggedInState = loggedInViewModel.getState();
        loggedInState.setUsername(response.getUsername());
        this.loggedInViewModel.notifyStateChanged();

        this.loginViewModel.setState(new LoginState());
        this.loginViewModel.notifyStateChanged();

        this.viewManagerModel.setState(SearchBarViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }

    /**
     * Updates view state to display a failed Login request.
     *
     * @param error the message describing the failure
     */
    @Override
    public void prepareFailView(final String error) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setLoginError(error);
        loginViewModel.notifyStateChanged();
    }
}
