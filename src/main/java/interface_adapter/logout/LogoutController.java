package interface_adapter.logout;

import use_case.logout.LogoutInputBoundary;

/**
 * Starts logout when the user presses the button.
 */
public class LogoutController {
    private final LogoutInputBoundary interactor;

    public LogoutController(LogoutInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute() {
        interactor.execute();
    }
}
