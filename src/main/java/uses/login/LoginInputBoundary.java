package uses.login;

/**
 * Input boundary of the log-in use case, which checks a username and password and starts the user's
 * session. Controllers call it to run the use case.
 */
public interface LoginInputBoundary {
    void execute(LoginInputData loginInputData);
}
