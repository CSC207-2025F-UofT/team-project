package interface_adapter.Login;

/**
 * Stores login form values and the current login error
 */
public class LoginState {
    private String username = "";
    private String loginError;
    private String password = "";

    /**
     * Returns the username
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the current login error message
     *
     * @return the login error message, or null if not set
     */
    public String getLoginError() {
        return loginError;
    }

    /**
     * Returens the stored password value
     *
     * @return the stored password value
     */
    public String getPassword() {
        return password;
    }

    /**
     * Updates the username
     * @param username the username associated with the account
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Updates the login error
     *
     * @param loginError the message shown when login fails
     */
    public void setLoginError(String loginError) {
        this.loginError = loginError;
    }

    /**
     * Updates the password
     * @param password the password given by the user
     */
    public void setPassword(String password) {
        this.password = password;
    }
}
