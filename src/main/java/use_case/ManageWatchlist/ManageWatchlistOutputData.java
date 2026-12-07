package use_case.ManageWatchlist;

/**
 * Stores the output data after a movie is added to or removed
 * from the watchlist.
 */
public final class ManageWatchlistOutputData {

    /** The ID of the movie. */
    private final String movieId;

    /** The title of the movie. */
    private final String movieTitle;

    /** The poster URL of the movie. */
    private final String posterUrl;

    /** The message indicating the result of the operation. */
    private final String message;

    /**
     * Creates the output data for managing the watchlist.
     *
     * @param id the movie ID
     * @param title the movie title
     * @param poster the movie poster URL
     * @param resultMessage the result message
     */
    public ManageWatchlistOutputData(final String id,
                                     final String title,
                                     final String poster,
                                     final String resultMessage) {
        this.movieId = id;
        this.movieTitle = title;
        this.posterUrl = poster;
        this.message = resultMessage;
    }

    /**
     * Returns the ID of the movie.
     *
     * @return the movie ID
     */
    public String getMovieId() {
        return movieId;
    }

    /**
     * Returns the title of the movie.
     *
     * @return the movie title
     */
    public String getMovieTitle() {
        return movieTitle;
    }

    /**
     * Returns the poster URL of the movie.
     *
     * @return the movie poster URL
     */
    public String getPosterUrl() {
        return posterUrl;
    }

    /**
     * Returns the message indicating the result of the operation.
     *
     * @return the result message
     */
    public String getMessage() {
        return message;
    }
}
