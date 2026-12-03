package use_case.logout;

import java.util.Objects;

import use_case.authentication.UserSession;

/**
 * Ends the current user's session.
 */
public class LogoutInteractor implements LogoutInputBoundary {

    private final UserSession userSession;
    private final LogoutOutputBoundary presenter;

    public LogoutInteractor(UserSession userSession,
                            LogoutOutputBoundary presenter) {
        this.userSession = Objects.requireNonNull(userSession);
        this.presenter = Objects.requireNonNull(presenter);
    }

    @Override
    public void execute() {
        if (userSession.getCurrentUser() == null) {
            presenter.prepareFailView("You are not logged in.");
            return;
        }

        userSession.clear();
        presenter.prepareSuccessView();
    }
}