package interface_adapter.logged_in;

/**
 * The signed-in screen only needs the username, never a password.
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
