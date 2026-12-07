
package interface_adapter.Signup;

import interface_adapter.ViewManagerModel;
import interface_adapter.Login.LoginState;
import interface_adapter.Login.LoginViewModel;
import use_case.Signup.SignupOutputBoundary;
import use_case.Signup.SignupOutputData;

/**
 * Updates signup and login view state in response to signup outcomes.
 */
public class SignupPresenter implements SignupOutputBoundary {

    /**
     * The view model for the signup form.
     */
    private final SignupViewModel signupViewModel;

    /**
     * The view model for the login form.
     */
    private final LoginViewModel loginViewModel;

    /**
     * The model responsible for application navigation.
     */
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates a SignupPresenter with the required dependencies.
     *
     * @param managerModel the model for application navigation
     * @param signupModel the view model for the signup form
     * @param loginModel the view model for the login form
     */
    public SignupPresenter(final ViewManagerModel managerModel,
                           final SignupViewModel signupModel,
                           final LoginViewModel loginModel) {
        this.viewManagerModel = managerModel;
        this.signupViewModel = signupModel;
        this.loginViewModel = loginModel;
    }

    /**
     * Updates view state to reflect a successful Signup request.
     *
     * @param response the successful use case response
     */
    @Override
    public void prepareSuccessView(final SignupOutputData response) {
        // On success, switch to the login view.
        final LoginState loginState = loginViewModel.getState();
        loginState.setUsername(response.getUsername());
        loginViewModel.notifyStateChanged();

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    /**
     * Updates view state to display a failed Signup request.
     *
     * @param error the message describing the failure
     */
    @Override
    public void prepareFailView(final String error) {
        final SignupState signupState = signupViewModel.getState();
        signupState.setUsernameError(error);
        signupViewModel.notifyStateChanged();
    }

    /**
     * Requests navigation to the login view.
     */
    @Override
    public void switchToLoginView() {
        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
