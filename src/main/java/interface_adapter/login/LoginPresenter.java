package interface_adapter.login;

import interface_adapter.forgot_password.ForgotPasswordViewModel;
import interface_adapter.register.RegisterViewModel;
import use_case.login.LoginOutputBoundary;
import interface_adapter.ViewManagerModel;
import use_case.login.LoginOutputData;

public class LoginPresenter implements LoginOutputBoundary {
    private final ViewManagerModel viewManagerModel;
    private final RegisterViewModel registerViewModel;
    private final LoginViewModel loginViewModel;
    private final ForgotPasswordViewModel forgotPasswordViewModel;

    public LoginPresenter(ViewManagerModel viewManagerModel, RegisterViewModel registerViewModel,
                          LoginViewModel loginViewModel, ForgotPasswordViewModel forgotPasswordViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.registerViewModel = registerViewModel;
        this.loginViewModel = loginViewModel;
        this.forgotPasswordViewModel = forgotPasswordViewModel;
    }

    public void switchToRegisterView(){
        LoginState loginState = loginViewModel.getState();
        loginState.setAction(LoginState.LoginViewActions.CLEAR_FIELDS);
        loginViewModel.notifyStateChanged();

        viewManagerModel.setState(registerViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
        loginViewModel.resetState();
    }

    public void prepareFailView(LoginOutputData loginOutputData){
        LoginState loginState = loginViewModel.getState();
        loginState.setErrorMessage(loginOutputData.getMessage());
        loginState.setAction(LoginState.LoginViewActions.MESSAGE);
        loginViewModel.notifyStateChanged();
    }

    public void prepareSuccessView(){
        LoginState loginState = loginViewModel.getState();
        loginState.setAction(LoginState.LoginViewActions.CLEAR_FIELDS);
        loginViewModel.notifyStateChanged();

        viewManagerModel.setState("after main");
        viewManagerModel.notifyViewChanged();
    }

    public void switchToForgotPasswordView(){
        LoginState loginState = loginViewModel.getState();
        loginState.setAction(LoginState.LoginViewActions.CLEAR_FIELDS);
        loginViewModel.notifyStateChanged();

        viewManagerModel.setState(forgotPasswordViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
