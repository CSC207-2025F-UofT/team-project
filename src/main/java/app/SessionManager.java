
package app;

public class SessionManager {

    private String userId;
    private String username;

    public void login(String userId, String username) {
        this.userId = userId;
        this.username = username;
    }

    public void logout() {
        this.userId = null;
        this.username = null;
    }

    public boolean isLoggedIn() {
        return userId != null;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }
}
