package adapters.login;

import adapters.ViewManagerModel;
import uses.login.LoginOutputBoundary;
import uses.login.LoginOutputData;

public class LoginPresenter implements LoginOutputBoundary {
    private final LoginViewModel loginViewModel;
    private final ViewManagerModel viewManagerModel;
    private final String nextViewName;

    public LoginPresenter(LoginViewModel loginViewModel, ViewManagerModel viewManagerModel,
                          String nextViewName) {
        this.loginViewModel = loginViewModel;
        this.viewManagerModel = viewManagerModel;
        this.nextViewName = nextViewName;
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        // Tells the view that the request has finished.
        loginViewModel.setState(new LoginState());
        loginViewModel.firePropertyChanged();
        viewManagerModel.setActiveView(nextViewName);
        viewManagerModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error) {
        // A new state, so that errors from earlier attempts are not shown again.
        LoginState loginState = new LoginState();
        loginState.setUsernameError(error);
        loginViewModel.setState(loginState);
        loginViewModel.firePropertyChanged();
    }
}
