package interface_adapter.Signup;

import use_case.Signup.SignupInputBoundary;
import use_case.Signup.SignupInputData;

/**
 * Converts signup form input into a request for the Signup Use Case.
 */

public class SignupController {
    private final SignupInputBoundary signupInteractor;

    /**
     * Creates a SignupController with the dependencies required for its operation
     *
     * @param signupInteractor the input boundary for the Signup Use Case
     */
    public SignupController(SignupInputBoundary signupInteractor) {
        this.signupInteractor = signupInteractor;
    }

    /**
     * Executes the Signup Use Case
     *
     * @param username the username associated with the account
     * @param password1 the password entered in the signup form
     * @param repeatedPassword the repeated password used to confirm the signup password
     */
    public void execute(String username, String password1, String repeatedPassword) {
        final SignupInputData signupInputData = new SignupInputData(
                username, password1, repeatedPassword);

        signupInteractor.execute(signupInputData);
    }

    /**
     * Requests navigation to the login view
     */
    public void switchToLoginView() {
        signupInteractor.switchToLoginView();
    }
}
