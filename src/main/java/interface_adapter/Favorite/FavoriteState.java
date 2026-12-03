package interface_adapter.Favorite;

/** UI state for the latest add-to-favourites request. */
public class FavoriteState {
    private final String username;
    private final int tmdbMovieId;
    private final String message;
    private final boolean successful;

    /**
     * Captures the feedback for one add request.
     *
     * @param username account that owns the favorites
     * @param tmdbMovieId TMDB identifier of the selected movie
     * @param message feedback to display
     * @param successful whether the movie was added
     */
    public FavoriteState(String username, int tmdbMovieId, String message, boolean successful) {
        this.username = username;
        this.tmdbMovieId = tmdbMovieId;
        this.message = message;
        this.successful = successful;
    }

    /**
     * Returns the account associated with this request.
     *
     * @return the account name
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the selected TMDB movie ID.
     *
     * @return the TMDB identifier
     */
    public int getTmdbMovieId() {
        return tmdbMovieId;
    }

    /**
     * Returns the feedback intended for display.
     *
     * @return the feedback message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Reports whether the add request succeeded.
     *
     * @return true if the movie was added
     */
    public boolean isSuccessful() {
        return successful;
    }
}
