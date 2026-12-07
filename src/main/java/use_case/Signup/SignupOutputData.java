
package use_case.Signup;

/**
 * Contains the information returned after successful signup.
 */
public class SignupOutputData {

    /**
     * The username of the newly registered account.
     */
    private final String username;

    /**
     * Creates signup output data for a newly registered username.
     *
     * @param outputUsername the username of the newly registered account
     */
    public SignupOutputData(final String outputUsername) {
        this.username = outputUsername;
    }

    /**
     * Returns the username of the registered account.
     *
     * @return the registered username
     */
    public String getUsername() {
        return username;
    }
}
