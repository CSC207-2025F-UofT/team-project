
package interface_adapter.Login;

import use_case.Login.LoginInputBoundary;
import use_case.Login.LoginInputData;

/**
 * Converts login form input into a request for the Login Use Case.
 */
public class LoginController {

    /**
     * The input boundary for the Login Use Case.
     */
    private final LoginInputBoundary loginInteractor;

    /**
     * Creates a LoginController with the required dependencies.
     *
     * @param interactor the input boundary for the Login Use Case
     */
    public LoginController(final LoginInputBoundary interactor) {
        this.loginInteractor = interactor;
    }

    /**
     * Executes the Login Use Case.
     *
     * @param username the username associated with the account
     * @param password the password given by the user
     */
    public void execute(final String username, final String password) {
        final LoginInputData loginInputData = new LoginInputData(
                username, password);

        loginInteractor.execute(loginInputData);
    }
}
