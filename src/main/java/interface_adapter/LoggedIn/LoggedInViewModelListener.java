
package interface_adapter.LoggedIn;

/**
 * Receives notifications when the logged-in view model changes.
 */
public interface LoggedInViewModelListener {

    /**
     * Handles a notification that the logged-in state changed.
     */
    void stateChanged();

    /**
     * Handles a notification that the password changed.
     */
    void passwordChanged();
}
