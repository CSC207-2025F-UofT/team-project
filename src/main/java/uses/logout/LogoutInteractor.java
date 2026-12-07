package uses.logout;

import entity.User;
import uses.session.UserSession;

/**
 * Saves the logged-in user and then logs them out. If saving fails the user stays logged in,
 * so that their unsaved outfit changes are not lost.
 */
public final class LogoutInteractor implements LogoutInputBoundary {
    static final String NOT_LOGGED_IN = "You are not logged in.";
    static final String SAVE_FAILED =
            "Could not save your collections, so you are still logged in. Please try again.";

    private final UserSession session;
    private final LogoutDataAccessInterface dataAccess;
    private final LogoutOutputBoundary presenter;

    public LogoutInteractor(UserSession session, LogoutDataAccessInterface dataAccess,
                            LogoutOutputBoundary presenter) {
        this.session = session;
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        if (!session.isLoggedIn()) {
            presenter.prepareFailView(NOT_LOGGED_IN);
            return;
        }
        User user = session.getCurrentUser();
        try {
            dataAccess.save(user);
        } catch (RuntimeException exception) {
            presenter.prepareFailView(SAVE_FAILED);
            return;
        }
        session.logOut();
        presenter.prepareSuccessView(new LogoutOutputData(user.getUsername()));
    }
}
