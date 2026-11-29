package interface_adapter.sign_up;

import interface_adapter.ViewManagerModel;
import interface_adapter.log_in.LoginState;
import interface_adapter.log_in.LoginViewModel;
import use_case.sign_up.SignupOutputBoundary;
import use_case.sign_up.SignupOutputData;

/**
 * Turns what the Sign Up use case reports into what the screens show.
 */
public class SignUpPresenter implements SignupOutputBoundary {
    private final SignUpViewModel signupViewModel;
    private final LoginViewModel loginViewModel;
    private final ViewManagerModel viewManagerModel;

    public SignUpPresenter(SignUpViewModel signupViewModel, LoginViewModel loginViewModel,
                           ViewManagerModel viewManagerModel) {
        this.signupViewModel = signupViewModel;
        this.loginViewModel = loginViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(SignupOutputData outputData) {
        // Clear old errors on the Sign Up page
        signupViewModel.getState().setErrorMessage(null);
        signupViewModel.firePropertyChanged();

        // Fill in the Login page with the new username and a starting message
        LoginState loginState = loginViewModel.getState();
        loginState.setUsername(outputData.getUsername());
        loginState.setErrorMessage(null);
        loginState.setInfoMessage("Account created! Log in to start your adventure.");
        loginViewModel.firePropertyChanged();

        // Switch to the Login page
        viewManagerModel.setActiveView(LoginViewModel.VIEW_NAME);
        viewManagerModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        signupViewModel.getState().setErrorMessage(errorMessage);
        signupViewModel.firePropertyChanged();
    }
}