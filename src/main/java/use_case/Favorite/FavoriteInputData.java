package use_case.Favorite;

/** The data needed to add a TMDB movie to a Flicksy user's favourites. */
public class FavoriteInputData {
    private final String username;
    private final int tmdbMovieId;

    /**
     * Captures the account and movie selected for an add request.
     *
     * @param username account that owns the favorites
     * @param tmdbMovieId TMDB identifier of the selected movie
     */
    public FavoriteInputData(String username, int tmdbMovieId) {
        this.username = username;
        this.tmdbMovieId = tmdbMovieId;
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
