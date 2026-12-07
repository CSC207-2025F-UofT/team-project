package uses.saveUser;

import entity.User;
import uses.session.UserSession;

/**
 * Interactor for the save use case, which writes the logged-in user's collections to the database.
 */
public final class SaveUserInteractor implements SaveUserInputBoundary {
    static final String NOT_LOGGED_IN = "You are not logged in.";
    static final String SAVE_FAILED = "Could not save your collections. Please try again.";

    private final UserSession session;
    private final SaveUserDataAccessInterface dataAccess;
    private final SaveUserOutputBoundary presenter;

    public SaveUserInteractor(UserSession session, SaveUserDataAccessInterface dataAccess,
                              SaveUserOutputBoundary presenter) {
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
        presenter.prepareSuccessView(new SaveUserOutputData(user.getUsername()));
    }
}
