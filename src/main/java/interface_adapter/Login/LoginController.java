package interface_adapter.Login;

import user_case.Login.LoginInputBoundary;
import user_case.Login.LoginInputData;

/**
 * Converts login form input into a request for the Login Use Case
 */

public class LoginController {
    private final LoginInputBoundary loginInteractor;

    /**
     * Creates a LoginController with a dependencies required for its operation
     *
     * @param loginInteractor the input boundary for the Login Use Case
     */
    public LoginController(LoginInputBoundary loginInteractor) {
        this.loginInteractor = loginInteractor;
    }

    /**
     * Executes the Login Use Case
     *
     * @param username the username associated  with the acount
     * @param password the password given by the user
     */
    public void execute(String username, String password) {
        final LoginInputData loginInputData = new LoginInputData(
                username, password);

        loginInteractor.execute(loginInputData);
    }
}
