package use_case.Favorite;

/** Successful result returned by the add-to-favourites use case. */
public class FavoriteOutputData {
    private final String username;
    private final int tmdbMovieId;
    private final String message;

    /**
     * Captures the confirmed addition and its feedback.
     *
     * @param username account that owns the favorites
     * @param tmdbMovieId TMDB identifier of the selected movie
     * @param message feedback to display
     */
    public FavoriteOutputData(String username, int tmdbMovieId, String message) {
        this.username = username;
        this.tmdbMovieId = tmdbMovieId;
        this.message = message;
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
}
