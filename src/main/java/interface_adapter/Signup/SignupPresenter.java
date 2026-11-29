package interface_adapter.Signup;
import interface_adapter.ViewManagerModel;
import interface_adapter.Login.LoginState;
import interface_adapter.Login.LoginViewModel;
import user_case.Signup.SignupOutputBoundary;
import user_case.Signup.SignupOutputData;

/**
 * Updates signup and login view state in response to sign up outcomes
 */
public class SignupPresenter implements SignupOutputBoundary {
    private final SignupViewModel signupViewModel;
    private final LoginViewModel loginViewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates a SignupPresenter with the dependencies required for its operation
     *
     * @param viewManagerModel the model responsible for application navigation
     * @param signupViewModel the view model for the signup form
     * @param loginViewModel the view model for login form
     */
    public SignupPresenter(ViewManagerModel viewManagerModel,
                           SignupViewModel signupViewModel,
                           LoginViewModel loginViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.signupViewModel = signupViewModel;
        this.loginViewModel = loginViewModel;
    }

    /**
     * Updates view state to reflect a successful Signup request
     *
     * @param response the successful use case response
     */
    @Override
    public void prepareSuccessView(SignupOutputData response) {
        // On success, switch to the login view.
        final LoginState loginState = loginViewModel.getState();
        loginState.setUsername(response.getUsername());
        loginViewModel.notifyStateChanged();

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    /**
     * Updates view state to display a failed Signup request
     *
     * @param error the message describing the failure
     */
    @Override
    public void prepareFailView(String error) {
        final SignupState signupState = signupViewModel.getState();
        signupState.setUsernameError(error);
        signupViewModel.notifyStateChanged();
    }

    /**
     * Requests navigation to the login view
     */
    @Override
    public void switchToLoginView() {
        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
