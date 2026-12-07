
package interface_adapter.LoggedIn;

/**
 * Stores the state of the currently logged-in user.
 */
public class LoggedInState {

    /**
     * The username of the logged-in user.
     */
    private String username = "";

    /**
     * The stored password value.
     */
    private String password = "";

    /**
     * The current password error message.
     */
    private String passwordError;

    /**
     * Creates a copy of an existing logged-in state.
     *
     * @param copy the state to copy
     */
    public LoggedInState(final LoggedInState copy) {
        username = copy.username;
        password = copy.password;
        passwordError = copy.passwordError;
    }

    /**
     * Creates a logged-in state with default values.
     */
    public LoggedInState() {
    }

    /**
     * Returns the username.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Updates the username.
     *
     * @param newUsername the new username
     */
    public void setUsername(final String newUsername) {
        this.username = newUsername;
    }

    /**
     * Returns the stored password value.
     *
     * @return the stored password value
     */
    public String getPassword() {
        return password;
    }

    /**
     * Updates the password.
     *
     * @param newPassword the new password
     */
    public void setPassword(final String newPassword) {
        this.password = newPassword;
    }

    /**
     * Updates the password error message.
     *
     * @param newPasswordError the new password error message
     */
    public void setPasswordError(final String newPasswordError) {
        this.passwordError = newPasswordError;
    }

    /**
     * Returns the current password error message.
     *
     * @return the password error message, or null if not set
     */
    public String getPasswordError() {
        return passwordError;
    }
}
