package uses.login;

/**
 * The result of a successful run of the log-in use case, which checks a username and password and
 * starts the user's session.
 */
public class LoginOutputData {
    private final String username;

    public LoginOutputData(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
