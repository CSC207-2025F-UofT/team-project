package interface_adapter.login;

import java.util.Objects;

import interface_adapter.home.HomeViewModel;
import interface_adapter.ViewManagerModel;
import use_case.authentication.UserSession;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

/**
 * Updates the login view and opens the home page after login.
 */
public class LoginPresenter implements LoginOutputBoundary {

    private final LoginViewModel loginViewModel;
    private final HomeViewModel homeViewModel;
    private final ViewManagerModel viewManagerModel;
    private final UserSession userSession;

    public LoginPresenter(
            LoginViewModel loginViewModel,
            HomeViewModel homeViewModel,
            ViewManagerModel viewManagerModel,
            UserSession userSession) {
        this.loginViewModel = Objects.requireNonNull(loginViewModel);
        this.homeViewModel = Objects.requireNonNull(homeViewModel);
        this.viewManagerModel = Objects.requireNonNull(viewManagerModel);
        this.userSession = Objects.requireNonNull(userSession);
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        LoginState loginState = loginViewModel.getState();
        loginState.setEmail("");
        loginState.setErrorMessage("");
        loginViewModel.notifyStateChanged();

        homeViewModel.getState().setUser(
                Objects.requireNonNull(
                        userSession.getCurrentUser(),
                        "A successful login must establish a session."));
        homeViewModel.notifyStateChanged();

        viewManagerModel.setState(HomeViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        loginViewModel.getState().setErrorMessage(errorMessage);
        loginViewModel.notifyStateChanged();
    }
}