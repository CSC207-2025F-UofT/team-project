package interface_adapter.log_in;

import interface_adapter.ViewManagerModel;
import use_case.log_in.LoginOutputBoundary;
import use_case.log_in.LoginOutputData;

/**
 * Turns what the Log_n use case reports into what the screens show.
 */
public class LoginPresenter implements LoginOutputBoundary {
    private final LoginViewModel loginViewModel;
    private final ViewManagerModel viewManagerModel;
    private final String loggedInViewName;

    public LoginPresenter(LoginViewModel loginViewModel, ViewManagerModel viewManagerModel,
                          String loggedInViewName) {
        this.loginViewModel = loginViewModel;
        this.viewManagerModel = viewManagerModel;
        this.loggedInViewName = loggedInViewName;
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        // Clear the Login page
        LoginState state = loginViewModel.getState();
        state.setErrorMessage(null);
        state.setInfoMessage(null);
        state.setUsername("");
        loginViewModel.firePropertyChanged();

        // Open the homepage
        viewManagerModel.setActiveView(loggedInViewName);
        viewManagerModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        LoginState state = loginViewModel.getState();
        state.setInfoMessage(null);
        state.setErrorMessage(errorMessage);
        loginViewModel.firePropertyChanged();
    }
}