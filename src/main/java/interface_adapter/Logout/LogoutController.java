package interface_adapter.Logout;
import user_case.Logout.LogoutInputBoundary;

/**
 * Delegates logout actions from the view to the Logout Use Case
 */
public class LogoutController {
    private LogoutInputBoundary logoutInteractor;

    /**
     * Creates a LogoutController with the dependencies required for its operation
     *
     * @param logoutInteractor the input boundary for the Logout Use Case
     */
    public LogoutController(LogoutInputBoundary logoutInteractor) {
        this.logoutInteractor = logoutInteractor;
    }

    /**
     * Executes the Logout Use Case
     */
    public void execute() {
        logoutInteractor.execute();
    }
}
