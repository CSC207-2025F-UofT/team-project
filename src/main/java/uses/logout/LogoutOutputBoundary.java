package uses.logout;

public interface LogoutOutputBoundary {
    void prepareSuccessView(LogoutOutputData outputData);

    /**
     * Shows why the user could not be logged out.
     *
     * @param errorMessage a message that is safe to show the user
     */
    void prepareFailView(String errorMessage);
}
