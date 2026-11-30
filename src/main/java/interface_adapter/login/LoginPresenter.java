package interface_adapter.login;

import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

public class LoginPresenter implements LoginOutputBoundary {
    private final LoginViewModel viewModel;

    public LoginPresenter(LoginViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        viewModel.setLoggedInUser(outputData);
        viewModel.setMessage("Welcome back, " + outputData.getUsername() + "! You are now logged in.");
        viewModel.fireLoginResult();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setLoggedInUser(null);
        viewModel.setMessage(errorMessage);
        viewModel.fireLoginResult();
    }
}