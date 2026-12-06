package interface_adapter.logout;

import java.util.Objects;

import interface_adapter.home.HomeState;
import interface_adapter.home.HomeViewModel;
import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import use_case.logout.LogoutOutputBoundary;

/**
 * Returns the user to the login page after logout.
 */
public class LogoutPresenter implements LogoutOutputBoundary {

    private final LoginViewModel loginViewModel;
    private final HomeViewModel homeViewModel;
    private final ViewManagerModel viewManagerModel;

    public LogoutPresenter(
            LoginViewModel loginViewModel,
            HomeViewModel homeViewModel,
            ViewManagerModel viewManagerModel) {
        this.loginViewModel = Objects.requireNonNull(loginViewModel);
        this.homeViewModel = Objects.requireNonNull(homeViewModel);
        this.viewManagerModel = Objects.requireNonNull(viewManagerModel);
    }

    @Override
    public void prepareSuccessView() {
        homeViewModel.setState(new HomeState());

        loginViewModel.getState().setEmail("");
        loginViewModel.getState().setErrorMessage("");
        loginViewModel.notifyStateChanged();

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        loginViewModel.getState().setErrorMessage(errorMessage);
        loginViewModel.notifyStateChanged();

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}