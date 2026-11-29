package interface_adapter.logged_in;

public class LoggedInState {

    private String username = "";
    private String password = "";
    private String passwordError;

    private boolean spotifyConnected = false;
    private String spotifyDisplayName = "";
    private String spotifyError;

    public LoggedInState(LoggedInState copy) {
        username = copy.username;
        password = copy.password;
        passwordError = copy.passwordError;

        spotifyConnected = copy.spotifyConnected;
        spotifyDisplayName = copy.spotifyDisplayName;
        spotifyError = copy.spotifyError;
    }

    public LoggedInState() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public void setPasswordError(String passwordError) {
        this.passwordError = passwordError;
    }

    public String getPasswordError() {
        return passwordError;
    }

    public boolean isSpotifyConnected() {
        return spotifyConnected;
    }

    public void setSpotifyConnected(boolean spotifyConnected) {
        this.spotifyConnected = spotifyConnected;
    }

    public String getSpotifyDisplayName() {
        return spotifyDisplayName;
    }

    public void setSpotifyDisplayName(String spotifyDisplayName) {
        this.spotifyDisplayName = spotifyDisplayName;
    }

    public String getSpotifyError() {
        return spotifyError;
    }

    public void setSpotifyError(String spotifyError) {
        this.spotifyError = spotifyError;
    }
}