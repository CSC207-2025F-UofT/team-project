package org.example.cocktailcraft.interface_adapter.login;

import org.example.cocktailcraft.use_case.login.LoginOutputBoundary;
import org.example.cocktailcraft.use_case.login.LoginOutputData;

public class LoginPresenter implements LoginOutputBoundary {

    private final LoginViewModel loginViewModel;

    public LoginPresenter(LoginViewModel loginViewModel) {
        this.loginViewModel = loginViewModel;
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        final LoginState state = new LoginState();

        state.setUsername(outputData.getUsername());
        state.setLoginSuccessful(true);

        loginViewModel.setState(state);
        loginViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final LoginState state = new LoginState();

        state.setErrorMessage(errorMessage);
        state.setLoginSuccessful(false);

        loginViewModel.setState(state);
        loginViewModel.notifyStateChanged();
    }
}
