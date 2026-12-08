package UseCases.Core;

public class SpotifyAuthorizationRequiredException extends RuntimeException {
    public SpotifyAuthorizationRequiredException(String message) {
        super(message);
    }

    public SpotifyAuthorizationRequiredException(String message, Throwable cause) {
        super(message, cause);
    }
}
