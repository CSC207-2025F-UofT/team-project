package use_case.search_tracks;

/**
 * Thrown by a {@link TrackSearchDataAccessInterface} when a search cannot be completed.
 * Its message is meant to be shown to the user.
 */
public class TrackSearchException extends Exception {

    public TrackSearchException(String message) {
        super(message);
    }

    public TrackSearchException(String message, Throwable cause) {
        super(message, cause);
    }
}
