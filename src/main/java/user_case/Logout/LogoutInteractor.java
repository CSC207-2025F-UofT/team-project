package user_case.Logout;

/**
 * Clears the active user session and reports the logout result
 */
public class LogoutInteractor implements LogoutInputBoundary{
    private LogoutUserDataAccessInterface userDataAccessObject;
    private LogoutOutputBoundary logoutPresenter;

    /**
     * Creates LogoutInteractor with the dependencies required for its operation
     * @param logoutUserDataAccessInterface the session data access interface for logout
     * @param logoutOutputBoundary the output boundary for the Logout Use Case
     */
    public LogoutInteractor(LogoutUserDataAccessInterface logoutUserDataAccessInterface,
                            LogoutOutputBoundary logoutOutputBoundary){
        this.userDataAccessObject = logoutUserDataAccessInterface;
        this.logoutPresenter = logoutOutputBoundary;
    }

    /**
     * Executes the Logout Use Case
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
