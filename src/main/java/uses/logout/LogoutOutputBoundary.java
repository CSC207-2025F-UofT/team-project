package uses.logout;

/**
 * Output boundary of the log-out use case, which saves the user's collections and ends the session.
 * The presenter implements it.
 */
public interface LogoutOutputBoundary {
    void prepareSuccessView(LogoutOutputData outputData);

    /**
     * Shows why the user could not be logged out.
     *
     * @param errorMessage a message that is safe to show the user
     */
    void prepareFailView(String errorMessage);
}
