package use_case.Favorite;

/** The data needed to add a TMDB movie to a Flicksy user's favourites. */
public class FavoriteInputData {
    private final String username;
    private final int tmdbMovieId;
    private final String title;

    /**
     * Captures the account and movie selected for an add request.
     *
     * @param username account that owns the favorites
     * @param tmdbMovieId TMDB identifier of the selected movie
     */
    public FavoriteInputData(String username, int tmdbMovieId) {
        this(username, tmdbMovieId, null);
    }

    /**
     * Captures the selected search result.
     * @param username current account
     * @param tmdbMovieId selected TMDB ID
     * @param title selected title, or null for an ID-only caller
     */
    public FavoriteInputData(String username, int tmdbMovieId, String title) {
        this.title = title;
        this.username = username;
        this.tmdbMovieId = tmdbMovieId;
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
