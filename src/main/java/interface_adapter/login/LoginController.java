package interface_adapter.login;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInputData;

public class LoginController {
    private final LoginInputBoundary loginInteractor;

    public LoginController(LoginInputBoundary loginInteractor) {
        this.loginInteractor = loginInteractor;
    }

    public void execute(String usernameOrEmail, char[] password) {
        LoginInputData loginInputData = new LoginInputData(usernameOrEmail, new String(password));
        loginInteractor.execute(loginInputData);
    }

    public void switchToRegisterView() {
        loginInteractor.switchToRegisterView();
    }

    public void switchToForgotPasswordView() {
        loginInteractor.switchToForgotPasswordView();
    }
}
