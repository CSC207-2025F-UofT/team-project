package SpotifyApi;

import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.SpotifyHttpManager;
import java.net.URI;

public class SpotifyConfig {
    private final String clientId;
    private final String clientSecret;
    private final URI redirectUri;

    public SpotifyConfig() {
        this.clientId = "b35d82ba6c844a83b07b3cb18628601e";
        this.clientSecret = "c522446f32a64152bc0a053a034a2e65";
        this.redirectUri = SpotifyHttpManager.makeUri("http://127.0.0");
    }


    public SpotifyApi createBaseSpotifyApi() {
        return new SpotifyApi.Builder()
                .setClientId(clientId)
                .setClientSecret(clientSecret)
                .setRedirectUri(redirectUri)
                .build();
    }

    public SpotifyApi createAuthenticatedSpotifyApi(String accessToken) {
        return new SpotifyApi.Builder()
                .setAccessToken(accessToken)
                .build();
    }
}
