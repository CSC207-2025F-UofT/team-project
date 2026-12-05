package use_case.logout;

public class LogoutInteractor implements LogoutInputBoundary {
    private final LogoutUserDataAccessInterface userDataAccess;
    private final LogoutOutputBoundary presenter;

    public LogoutInteractor(LogoutUserDataAccessInterface userDataAccess,
                            LogoutOutputBoundary presenter) {
        this.userDataAccess = userDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        String username = userDataAccess.getCurrentUsername();
        userDataAccess.setCurrentUsername(null); // end the "session"
        presenter.prepareSuccessView(new LogoutOutputData(username));
    }
}