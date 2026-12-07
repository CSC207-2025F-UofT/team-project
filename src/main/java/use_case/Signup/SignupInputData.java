
package use_case.Signup;

/**
 * Contains the information submitted for a new account registration.
 */
public class SignupInputData {

    /**
     * The requested account username.
     */
    private final String username;

    /**
     * The password chosen by the user.
     */
    private final String password;

    /**
     * The repeated password used for confirmation.
     */
    private final String repeatPassword;

    /**
     * Creates signup input data with a username and two password entries.
     *
     * @param inputUsername the requested account username
     * @param inputPassword the chosen password
     * @param inputRepeatPassword the password used for confirmation
     */
    public SignupInputData(final String inputUsername,
                           final String inputPassword,
                           final String inputRepeatPassword) {
        this.username = inputUsername;
        this.password = inputPassword;
        this.repeatPassword = inputRepeatPassword;
    }

    /**
     * Returns the requested username.
     *
     * @return the requested username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the chosen password.
     *
     * @return the chosen password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Returns the repeated password.
     *
     * @return the confirmation password
     */
    public String getRepeatPassword() {
        return repeatPassword;
    }
}
