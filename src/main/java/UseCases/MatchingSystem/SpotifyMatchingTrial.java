package UseCases.MatchingSystem;

import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.model_objects.credentials.ClientCredentials;
import se.michaelthelin.spotify.model_objects.specification.Track;
import se.michaelthelin.spotify.requests.authorization.client_credentials.ClientCredentialsRequest;

public class SpotifyMatchingTrial {
    public static void main(String[] args) {
        try {
            String clientId = requiredEnvironmentVariable("SPOTIFY_CLIENT_ID");
            String clientSecret = requiredEnvironmentVariable("SPOTIFY_CLIENT_SECRET");
                // 1. Initialize the API client
            SpotifyApi spotifyApi = new SpotifyApi.Builder()
                    .setClientId(clientId)
                    .setClientSecret(clientSecret)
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

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(name + " must be configured.");
        }
        return value;
    }
}

