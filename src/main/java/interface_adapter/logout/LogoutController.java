package interface_adapter.logout;

import java.util.Objects;

import use_case.logout.LogoutInputBoundary;

/**
 * Passes logout requests to the use case.
 */
public class LogoutController {

    private final LogoutInputBoundary logoutInteractor;

    public LogoutController(LogoutInputBoundary logoutInteractor) {
        this.logoutInteractor = Objects.requireNonNull(
                logoutInteractor, "Logout interactor cannot be null.");
    }

    public void execute() {
        logoutInteractor.execute();
    }
}