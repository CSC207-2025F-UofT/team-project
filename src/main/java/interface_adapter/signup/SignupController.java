package interface_adapter.signup;

import java.util.Objects;

import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInputData;

/**
 * Passes registration requests from the view to the use case.
 */
public class SignupController {
    private final SignupInputBoundary signupInteractor;

    /**
     * Creates the registration controller.
     *
     * @param signupInteractor the registration use case
     */
    public SignupController(SignupInputBoundary signupInteractor) {
        this.signupInteractor = Objects.requireNonNull(signupInteractor);
    }

    /**
     * Submits the registration details.
     *
     * @param displayName the user's display name
     * @param email the user's email address
     * @param password the chosen password
     * @param repeatPassword the password confirmation
     */
    public void execute(String displayName, String email,
                        String password, String repeatPassword) {
        SignupInputData inputData = new SignupInputData(
                displayName, email, password, repeatPassword);
        signupInteractor.execute(inputData);
    }
}