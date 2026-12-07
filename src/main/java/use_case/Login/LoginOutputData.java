
package use_case.Login;

/**
 * Carries the authenticated username to the login presenter.
 */
public class LoginOutputData {

    /**
     * The authenticated username.
     */
    private final String username;

    /**
     * Creates LoginOutputData with the authenticated username.
     *
     * @param outputUsername the username associated with the account
     */
    public LoginOutputData(final String outputUsername) {
        this.username = outputUsername;
    }

    /**
     * Returns the username.
     *
     * @return username
     */
    public String getUsername() {
        return username;
    }
}
