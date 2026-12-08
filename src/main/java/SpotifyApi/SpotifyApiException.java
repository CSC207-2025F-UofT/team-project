package SpotifyApi;

public class SpotifyApiException extends RuntimeException {
    private final int statusCode;
    private final String spotifyErrorCode;

    public SpotifyApiException(String message, int statusCode, String spotifyErrorCode) {
        super(message);
        this.statusCode = statusCode;
        this.spotifyErrorCode = spotifyErrorCode;
    }

    public SpotifyApiException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 0;
        this.spotifyErrorCode = null;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getSpotifyErrorCode() {
        return spotifyErrorCode;
    }
}
