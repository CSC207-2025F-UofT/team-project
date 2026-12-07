package uses.signup;

/**
 * Input boundary of the sign-up use case, which validates a new account, saves it and logs the user
 * in. Controllers call it to run the use case.
 */
public interface SignupInputBoundary {
    void execute(SignupInputData signupInputData);
}
