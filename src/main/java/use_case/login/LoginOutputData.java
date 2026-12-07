package use_case.login;

/**
 * Output Data for the Login Use Case.
 */
public class LoginOutputData {

    private final String username;

    private final String spotifyDisplayName;

    public LoginOutputData(
            String username, String spotifyDisplayName) {

        this.username = username;
        this.spotifyDisplayName = spotifyDisplayName;
    }

    public String getSpotifyDisplayName() {
        return spotifyDisplayName;
    }

    public String getUsername() {
        return username;
    }

}
