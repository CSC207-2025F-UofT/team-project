package user_case.Logout;

/**
 * Carries the previous username after logout
 */
public class LogoutOutputData {
    private final String username;

    /**
     * Creates LogoutOutputData with the dependencies required for its operation
     * @param username the username associated with the account
     */
    public LogoutOutputData(String username) {
        this.username = username;
    }

    /**
     * Returns the username
     * @return username of the user who logged out
     */
    public String getUsername(){
        return username;
    }
}
