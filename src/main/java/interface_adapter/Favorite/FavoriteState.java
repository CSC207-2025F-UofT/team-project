package interface_adapter.Favorite;

/** UI state for the latest add-to-favourites request. */
public class FavoriteState {
    /** Account that submitted the request. */
    private final String accountName;
    /** TMDB ID of the selected movie. */
    private final int movieId;
    /** Feedback to display. */
    private final String feedback;
    /** Whether the movie was added. */
    private final boolean added;

    /**
     * Captures the feedback for one add request.
     *
     * @param username account that owns the favorites
     * @param tmdbMovieId TMDB identifier of the selected movie
     * @param message feedback to display
     * @param successful whether the movie was added
     */
    public FavoriteState(final String username, final int tmdbMovieId,
                         final String message, final boolean successful) {
        accountName = username;
        movieId = tmdbMovieId;
        feedback = message;
        added = successful;
    }

    /**
     * Returns the account associated with this request.
     *
     * @return the account name
     */
    public String getUsername() {
        return accountName;
    }

    /**
     * Returns the selected TMDB movie ID.
     *
     * @return the TMDB identifier
     */
    public int getTmdbMovieId() {
        return movieId;
    }

    /**
     * Returns the feedback intended for display.
     *
     * @return the feedback message
     */
    public String getMessage() {
        return feedback;
    }

    /**
     * Reports whether the add request succeeded.
     *
     * @return true if the movie was added
     */
    public boolean isSuccessful() {
        return added;
    }
}
