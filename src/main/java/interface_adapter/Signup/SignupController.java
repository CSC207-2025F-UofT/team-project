
package interface_adapter.Signup;

import use_case.Signup.SignupInputBoundary;
import use_case.Signup.SignupInputData;

/**
 * Converts signup form input into a request for the Signup Use Case.
 */
public class SignupController {

    /**
     * The input boundary for the Signup Use Case.
     */
    private final SignupInputBoundary signupInteractor;

    /**
     * Creates a SignupController with the required dependencies.
     *
     * @param interactor the input boundary for the Signup Use Case
     */
    public SignupController(final SignupInputBoundary interactor) {
        this.signupInteractor = interactor;
    }

    /**
     * Executes the Signup Use Case.
     *
     * @param username the username associated with the account
     * @param password1 the password entered in the signup form
     * @param repeatedPassword the password entered for confirmation
     */
    public void execute(final String username,
                        final String password1,
                        final String repeatedPassword) {
        final SignupInputData signupInputData = new SignupInputData(
                username, password1, repeatedPassword);

        signupInteractor.execute(signupInputData);
    }

    /**
     * Requests navigation to the login view.
     */
    public void switchToLoginView() {
        signupInteractor.switchToLoginView();
    }
}
