package use_case.sign_up;

/** Identifies the newly registered account for confirmation and navigation to Login. */
public class SignUpOutputData {
    private final int uniqueUserId;
    private final String username;

    public SignUpOutputData(int uniqueUserId, String username) {
        this.uniqueUserId = uniqueUserId;
        this.username = username;
    }

    public int getUniqueUserId() {
        return uniqueUserId;
    }

    public String getUsername() {
        return username;
    }
}
