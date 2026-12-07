
package use_case.Logout;

/**
 * Clears the active user session and reports the logout result.
 */
public class LogoutInteractor implements LogoutInputBoundary {

    /**
     * The data access interface for user session operations.
     */
    private LogoutUserDataAccessInterface userDataAccessObject;

    /**
     * The output boundary for the Logout Use Case.
     */
    private LogoutOutputBoundary logoutPresenter;

    /**
     * Creates a LogoutInteractor with the required dependencies.
     *
     * @param logoutUserDataAccessInterface the session data access interface
     * @param logoutOutputBoundary the output boundary for the Logout Use Case
     */
    public LogoutInteractor(
            final LogoutUserDataAccessInterface logoutUserDataAccessInterface,
            final LogoutOutputBoundary logoutOutputBoundary) {
        this.userDataAccessObject = logoutUserDataAccessInterface;
        this.logoutPresenter = logoutOutputBoundary;
    }

    /**
     * Executes the Logout Use Case.
     */
    @Override
    public void execute() {
        String username = userDataAccessObject.getUsername();

        userDataAccessObject.setCurrentUsername(null);

        LogoutOutputData outputData =
                new LogoutOutputData(username);

        logoutPresenter.prepareSuccessView(outputData);
    }
}
