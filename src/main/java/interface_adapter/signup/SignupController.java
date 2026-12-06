package interface_adapter.signup;

import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInputData;

/**
 * The Controller for the Signup Use Case.
 */
public class SignupController {

    private final SignupInputBoundary signupUseCaseInteractor;

    public SignupController(SignupInputBoundary signupUseCaseInteractor) {
        this.signupUseCaseInteractor = signupUseCaseInteractor;
    }

    /**
     * Executes the Signup Use Case.
     * @param username the username to sign up
     * @param password the password
     * @param repeatPassword the password typed a second time
     */
    public void execute(String username, String password, String repeatPassword) {
        final SignupInputData signupInputData = new SignupInputData(username, password, repeatPassword);

        signupUseCaseInteractor.execute(signupInputData);
    }

    public void switchToLoginView() {
        signupUseCaseInteractor.switchToLoginView();
    }
}
