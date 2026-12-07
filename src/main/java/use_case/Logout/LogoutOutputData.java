
package use_case.Logout;

/**
 * Carries the previous username after logout.
 */
public class LogoutOutputData {

    /**
     * The username of the user who logged out.
     */
    private final String username;

    /**
     * Creates LogoutOutputData with the previous username.
     *
     * @param outputUsername the username associated with the account
     */
    public LogoutOutputData(final String outputUsername) {
        this.username = outputUsername;
    }

    /**
     * Returns the username.
     *
     * @return username of the user who logged out
     */
    public String getUsername() {
        return username;
    }
}
