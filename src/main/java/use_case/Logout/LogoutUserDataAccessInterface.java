
package use_case.Logout;

/**
 * Defines the session operations required for logout.
 */
public interface LogoutUserDataAccessInterface {

    /**
     * Returns the username.
     *
     * @return username
     */
    String getUsername();

    /**
     * Sets the current username for the active session.
     *
     * @param username the active username, or null to clear the session
     */
    void setCurrentUsername(String username);
}
