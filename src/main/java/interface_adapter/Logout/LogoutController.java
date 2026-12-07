
package interface_adapter.Logout;

import use_case.Logout.LogoutInputBoundary;

/**
 * Delegates logout actions from the view to the Logout Use Case.
 */
public class LogoutController {

    /**
     * The input boundary for the Logout Use Case.
     */
    private LogoutInputBoundary logoutInteractor;

    /**
     * Creates a LogoutController with the required dependencies.
     *
     * @param interactor the input boundary for the Logout Use Case
     */
    public LogoutController(final LogoutInputBoundary interactor) {
        this.logoutInteractor = interactor;
    }

    /**
     * Executes the Logout Use Case.
     */
    public void execute() {
        logoutInteractor.execute();
    }
}
