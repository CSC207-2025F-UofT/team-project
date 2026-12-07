package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.signup.SignupViewModel;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

public class LoginPresenter implements LoginOutputBoundary {
    private final ViewManagerModel viewManagerModel;
    private final LoginViewModel loginViewModel;
    private final DashboardViewModel dashboardViewModel;

    public LoginPresenter(ViewManagerModel viewManagerModel,
                          LoginViewModel loginViewModel,
                          DashboardViewModel dashboardViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.loginViewModel = loginViewModel;
        this.dashboardViewModel = dashboardViewModel;
    }

    @Override
    // CONNECT TO KADEN DASHBOARD
    public void prepareSuccessView(LoginOutputData loginOutputData) {
        final LoginState loginState = loginViewModel.getState();

        loginState.setLoginError(null);
        System.out.println("Credentials verified for: "
                + loginOutputData.getUsername());

        loginViewModel.notifyStateChanged();

        dashboardViewModel.getState().setUsername(loginOutputData.getUsername());
        dashboardViewModel.getState().setTBucks(loginOutputData.getTBucks());
        dashboardViewModel.getState().setIsAdmin(loginOutputData.getIsAdmin());
        dashboardViewModel.notifyStateChanged();

        viewManagerModel.setState(DashboardViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
    @Override
    public void prepareFailView(String errorMessage) {
        final LoginState loginState = loginViewModel.getState();

        loginState.setLoginError(errorMessage);

        loginViewModel.notifyStateChanged();
    }

    @Override
    public void switchToSignupView() {
        viewManagerModel.setState(SignupViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
