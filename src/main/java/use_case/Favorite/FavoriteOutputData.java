package use_case.Favorite;

/** Successful result returned by the add-to-favourites use case. */
public class FavoriteOutputData {
    /** Account that owns the movie selection. */
    private final String username;
    /** TMDB ID of the selected movie. */
    private final int tmdbMovieId;
    /** Feedback displayed after adding a movie. */
    private final String message;

    /**
     * Captures the confirmed addition and its feedback.
     *
     * @param account account that owns the favorites
     * @param selectedId TMDB identifier of the selected movie
     * @param feedback feedback to display
     */
    public FavoriteOutputData(
            final String account, final int selectedId, final String feedback) {
        this.username = account;
        this.tmdbMovieId = selectedId;
        this.message = feedback;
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
