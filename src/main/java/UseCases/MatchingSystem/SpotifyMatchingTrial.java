package UseCases.MatchingSystem;

import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.model_objects.credentials.ClientCredentials;
import se.michaelthelin.spotify.model_objects.specification.Track;
import se.michaelthelin.spotify.requests.authorization.client_credentials.ClientCredentialsRequest;

public class SpotifyMatchingTrial {
    private static final String CLIENT_ID = "b35d82ba6c844a83b07b3cb18628601e";
    private static final String CLIENT_SECRET = "c522446f32a64152bc0a053a034a2e65";

    public static void main(String[] args) {
        try {
                // 1. Initialize the API client
            SpotifyApi spotifyApi = new SpotifyApi.Builder()
                    .setClientId(CLIENT_ID)
                    .setClientSecret(CLIENT_SECRET)
                    .build();

                // 2. Request an access token
            ClientCredentialsRequest credentialsRequest = spotifyApi.clientCredentials().build();
            ClientCredentials credentials = credentialsRequest.execute();
            spotifyApi.setAccessToken(credentials.getAccessToken());

                // 3. Make a test API call (e.g., fetch a track by ID)
            Track track = spotifyApi.getTrack("3n3Ppam7vgaVa1iaRUc9Lp").build().execute();
            System.out.println("Track Name: " + track.getName());

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}

