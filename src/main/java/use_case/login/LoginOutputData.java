package use_case.login;

/**
 * The user information returned after a successful login.
 */
public class LoginOutputData {
    private final String userId;
    private final String displayName;

    public LoginOutputData(String userId, String displayName) {
        this.userId = userId;
        this.displayName = displayName;
    }

    public String getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName;
    }
}