package interface_adapter.logged_in;

/**
 * The state for the logged-in user.
 */
public class LoggedInState {
    private String username = "";

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
