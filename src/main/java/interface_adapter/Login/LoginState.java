
package interface_adapter.Login;

/**
 * Stores login form values and the current login error.
 */
public class LoginState {

    /**
     * The username entered by the user.
     */
    private String username = "";

    /**
     * The current login error message.
     */
    private String loginError;

    /**
     * The password entered by the user.
     */
    private String password = "";

    /**
     * Returns the username.
     *
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the current login error message.
     *
     * @return the login error message, or null if not set
     */
    public String getLoginError() {
        return loginError;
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
     * Updates the username.
     *
     * @param newUsername the username associated with the account
     */
    public void setUsername(final String newUsername) {
        this.username = newUsername;
    }

    /**
     * Updates the login error.
     *
     * @param newLoginError the message shown when login fails
     */
    public void setLoginError(final String newLoginError) {
        this.loginError = newLoginError;
    }

    /**
     * Updates the password.
     *
     * @param newPassword the password given by the user
     */
    public void setPassword(final String newPassword) {
        this.password = newPassword;
    }
}
