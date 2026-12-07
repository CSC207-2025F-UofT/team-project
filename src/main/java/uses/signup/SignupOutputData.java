package uses.signup;

/**
 * The result of a successful run of the sign-up use case, which validates a new account, saves it
 * and logs the user in.
 */
public class SignupOutputData {
    private final String username;

    public SignupOutputData(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

}
