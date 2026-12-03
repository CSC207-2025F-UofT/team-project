
package interface_adapter.login;

import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

public class LoginPresenter implements LoginOutputBoundary {

    private final LoginViewModel loginViewModel;

    public LoginPresenter(LoginViewModel loginViewModel) {
        this.loginViewModel = loginViewModel;
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        LoginState state = new LoginState();

        state.setUserId(outputData.getUserId());
        state.setUsername(outputData.getUsername());
        state.setLoggedIn(true);
        state.setErrorMessage("");

        loginViewModel.setState(state);
        loginViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        LoginState state = new LoginState();

        state.setLoggedIn(false);
        state.setErrorMessage(errorMessage);

        loginViewModel.setState(state);
        loginViewModel.firePropertyChanged();
    }
}
