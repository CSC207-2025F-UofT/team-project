package use_case.logout;

/**
 * Ends the local session and reports the former username to the presenter.
 */
public class LogoutInteractor implements LogoutInputBoundary {
    private final LogoutUserDataAccessInterface users;
    private final LogoutOutputBoundary presenter;

    public LogoutInteractor(LogoutUserDataAccessInterface users, LogoutOutputBoundary presenter) {
        this.users = users;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        String username = users.getCurrentUsername();
        users.setCurrentUsername(null);
        presenter.prepareSuccessView(new LogoutOutputData(username == null ? "" : username));
    }
}
