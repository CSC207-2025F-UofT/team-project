package uses.signup;

/**
 * Output boundary of the sign-up use case, which validates a new account, saves it and logs the
 * user in. The presenter implements it.
 */
public interface SignupOutputBoundary {
    void prepareSuccessView(SignupOutputData outputData);
    void prepareFailView(String errorMessage);
}
