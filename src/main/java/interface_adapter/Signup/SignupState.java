package interface_adapter.Signup;

/**
 * Stores the current signup from values and validation messages
 */
public class SignupState {
    private String username = "";
    private String usernameError;
    private String password = "";
    private String passwordError;
    private String repeatPassword = "";
    private String repeatPasswordError;

    /**
     * Returns the username
     *
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the current signup username error message
     *
     * @return the signup error message, or null if not set
     */
    public String getUsernameError() {
        return usernameError;
    }

    /**
     * Returns the stored password value
     *
     * @return stored password value
     */
    public String getPassword() {
        return password;
    }

    /**
     * Updates the username
     *
     * @param username the username associated with the account
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Updates the username error
     *
     * @param usernameError the username or signup validation message
     */
    public void setUsernameError(String usernameError) {
        this.usernameError = usernameError;
    }

    /**
     * Updates the password
     *
     * @param password the password supplied by the user
     */
    public void setPassword(String password) {
        this.password = password;
    }
}
