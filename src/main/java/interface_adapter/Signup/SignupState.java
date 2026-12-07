
package interface_adapter.Signup;

/**
 * Stores the current signup form values and validation messages.
 */
public class SignupState {

    /**
     * The username entered by the user.
     */
    private String username = "";

    /**
     * The current username validation error.
     */
    private String usernameError;

    /**
     * The password entered by the user.
     */
    private String password = "";

    /**
     * The current password validation error.
     */
    private String passwordError;

    /**
     * The repeated password entered for confirmation.
     */
    private String repeatPassword = "";

    /**
     * The current repeated password validation error.
     */
    private String repeatPasswordError;

    /**
     * Returns the username.
     *
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the current signup username error message.
     *
     * @return the signup error message, or null if not set
     */
    public String getUsernameError() {
        return usernameError;
    }

    /**
     * Returns the stored password value.
     *
     * @return stored password value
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
     * Updates the username error.
     *
     * @param newUsernameError the username or signup validation message
     */
    public void setUsernameError(final String newUsernameError) {
        this.usernameError = newUsernameError;
    }

    /**
     * Updates the password.
     *
     * @param newPassword the password supplied by the user
     */
    public void setPassword(final String newPassword) {
        this.password = newPassword;
    }
}
