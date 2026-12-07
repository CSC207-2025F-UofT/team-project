
package interface_adapter.Login;

/**
 * Receives notifications when the login view model changes.
 */
public interface LoginViewModelListener {

    /**
     * Handles a notification that the login view model state changed.
     */
    void stateChanged();
}
