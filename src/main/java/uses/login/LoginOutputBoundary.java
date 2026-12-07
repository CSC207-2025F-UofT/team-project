package uses.login;

/**
 * Output boundary of the log-in use case, which checks a username and password and starts the
 * user's session. The presenter implements it.
 */
public interface LoginOutputBoundary {
    void prepareSuccessView(LoginOutputData loginOutputData);
    void prepareFailView(String errorMessage);
}
