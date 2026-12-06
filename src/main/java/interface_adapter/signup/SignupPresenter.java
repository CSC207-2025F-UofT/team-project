package interface_adapter.signup;

import java.util.Objects;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import use_case.signup.SignupOutputBoundary;
import use_case.signup.SignupOutputData;

/**
 * Presents registration results and returns users to login.
 */
public class SignupPresenter implements SignupOutputBoundary {
    private final SignupViewModel signupViewModel;
    private final LoginViewModel loginViewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates the registration presenter.
     *
     * @param signupViewModel the registration view model
     * @param loginViewModel the login view model
     * @param viewManagerModel the page navigation model
     */
    public SignupPresenter(
            SignupViewModel signupViewModel,
            LoginViewModel loginViewModel,
            ViewManagerModel viewManagerModel) {
        this.signupViewModel = Objects.requireNonNull(signupViewModel);
        this.loginViewModel = Objects.requireNonNull(loginViewModel);
        this.viewManagerModel = Objects.requireNonNull(viewManagerModel);
    }

    @Override
    public void prepareSuccessView(SignupOutputData outputData) {
        signupViewModel.getState().setErrorMessage("");
        signupViewModel.notifyStateChanged();

        LoginState loginState = loginViewModel.getState();
        loginState.setEmail(outputData.getEmail());
        loginState.setErrorMessage("");
        loginViewModel.notifyStateChanged();

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        signupViewModel.getState().setErrorMessage(errorMessage);
        signupViewModel.notifyStateChanged();
    }
}