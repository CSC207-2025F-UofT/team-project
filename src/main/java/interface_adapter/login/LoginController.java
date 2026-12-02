package interface_adapter.login;

import java.util.Objects;

import use_case.login.LoginInputBoundary;
import use_case.login.LoginInputData;

/**
 * Passes login requests from the view to the use case.
 */
public class LoginController {

    private final LoginInputBoundary loginInteractor;

    public LoginController(LoginInputBoundary loginInteractor) {
        this.loginInteractor = Objects.requireNonNull(
                loginInteractor, "Login interactor cannot be null.");
    }

    public void execute(String email, String password) {
        LoginInputData inputData = new LoginInputData(email, password);
        loginInteractor.execute(inputData);
    }
}