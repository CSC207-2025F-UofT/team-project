package use_case.ManageWatchlist;

/**
 * Contains the input data for the Manage Watchlist use case.
 */
public final class ManageWatchlistInputData {

    /**
     * The username of the current user.
     */
    private final String username;

    /**
     * The ID of the selected movie.
     */
    private final String movieId;

    /**
     * The title of the selected movie.
     */
    private final String movieTitle;

    /**
     * The poster URL of the selected movie.
     */
    private final String posterUrl;

    /**
     * Creates the input data for managing the watchlist.
     *
     * @param user   the username
     * @param id     the movie ID
     * @param title  the movie title
     * @param poster the movie poster URL
     */
    public ManageWatchlistInputData(final String user,
                                    final String id,
                                    final String title,
                                    final String poster) {
        this.username = user;
        this.movieId = id;
        this.movieTitle = title;
        this.posterUrl = poster;
    }

    /**
     * Returns the username from the input data.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the ID of the chosen movie from the input data.
     *
     * @return the movie ID
     */
    public String getMovieId() {
        return movieId;
    }

    /**
     * Returns the title of the chosen movie from the input data.
     *
     * @return the movie title
     */
    public String getMovieTitle() {
        return movieTitle;
    }

    /**
     * Returns the poster URL of the chosen movie from the input data.
     *
     * @return the movie poster URL
     */
    public String getPosterUrl() {
        return posterUrl;
    }
}
