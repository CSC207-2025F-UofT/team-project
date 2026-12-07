package use_case.Favorite;

/** The data needed to add a TMDB movie to a Flicksy user's favourites. */
public class FavoriteInputData {
    /** Account that owns the movie selection. */
    private final String username;
    /** TMDB ID of the selected movie. */
    private final int tmdbMovieId;
    /** Title displayed for the movie. */
    private final String title;

    /**
     * Captures the account and movie selected for an add request.
     *
     * @param account account that owns the favorites
     * @param selectedId TMDB identifier of the selected movie
     */
    public FavoriteInputData(final String account, final int selectedId) {
        this(account, selectedId, null);
    }

    /**
     * Captures the selected search result.
     * @param account current account
     * @param selectedId selected TMDB ID
     * @param movieTitle selected title, or null for an ID-only caller
     */
    public FavoriteInputData(final String account, final int selectedId,
            final String movieTitle) {
        this.title = movieTitle;
        this.username = account;
        this.tmdbMovieId = selectedId;
    }

    /** @return the selected title, or null when unavailable */
    public String getTitle() {
        return title;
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
}
