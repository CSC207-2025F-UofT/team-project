
package use_case.Login;

/**
 * Holds the credentials submitted for Login.
 */
public class LoginInputData {

    /**
     * The username submitted by the user.
     */
    private final String username;

    /**
     * The password submitted by the user.
     */
    private final String password;

    /**
     * Creates LoginInputData with the submitted credentials.
     *
     * @param inputUsername the username associated with the account
     * @param inputPassword the password supplied by the user
     */
    public LoginInputData(final String inputUsername,
                          final String inputPassword) {
        this.username = inputUsername;
        this.password = inputPassword;
    }

    /**
     * Returns the username.
     *
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the stored password value.
     *
     * @return the stored password value
     */
    public String getPassword() {
        return password;
    }
}
