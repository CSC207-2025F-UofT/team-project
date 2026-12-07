package entities;

/**
 * A movie saved in a user's watchlist.
 * Only stores what the watchlist page needs: id, title and poster URL.
 */
public final class WatchlistMovie {

    /** The movie ID. */
    private final String id;

    /** The movie title. */
    private final String title;

    /** The movie poster URL. */
    private final String posterUrl;

    /**
     * Creates a watchlist movie.
     *
     * @param movieId the movie ID
     * @param movieTitle the movie title
     * @param moviePosterUrl the movie poster URL
     */
    public WatchlistMovie(final String movieId,
                          final String movieTitle,
                          final String moviePosterUrl) {
        this.id = movieId;
        this.title = movieTitle;
        this.posterUrl = moviePosterUrl;
    }

    /**
     * Returns the movie ID.
     *
     * @return the movie ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the movie title.
     *
     * @return the movie title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the movie poster URL.
     *
     * @return the movie poster URL
     */
    public String getPosterUrl() {
        return posterUrl;
    }
}
