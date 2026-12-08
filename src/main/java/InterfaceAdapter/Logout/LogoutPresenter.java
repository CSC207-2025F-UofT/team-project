package InterfaceAdapter.Logout;

import InterfaceAdapter.Login.LoginState;
import InterfaceAdapter.Login.LoginViewModel;
import InterfaceAdapter.LoggedIn.LoggedInState;
import InterfaceAdapter.LoggedIn.LoggedInViewModel;
import InterfaceAdapter.ViewManagerModel;
import UseCases.Logout.LogoutOutputBoundary;
import UseCases.Logout.LogoutOutputData;

public class LogoutPresenter implements LogoutOutputBoundary {
    private final LoginViewModel loginViewModel;
    private final LoggedInViewModel loggedInViewModel;
    private final ViewManagerModel viewManagerModel;

    public LogoutPresenter(
            LoginViewModel loginViewModel,
            LoggedInViewModel loggedInViewModel,
            ViewManagerModel viewManagerModel) {
        this.loginViewModel = loginViewModel;
        this.loggedInViewModel = loggedInViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(LogoutOutputData outputData) {
        loggedInViewModel.setState(new LoggedInState());
        loggedInViewModel.notifyStateChanged();

        LoginState loginState = new LoginState();
        loginState.setUsername(outputData.getUsername());
        loginViewModel.setState(loginState);
        loginViewModel.notifyStateChanged();

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
