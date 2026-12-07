package entities;

/**
 * Creates watchlist movie objects.
 */
public final class WatchlistMovieFactory {

    /**
     * Creates a movie for the watchlist.
     *
     * @param id the movie ID
     * @param title the movie title
     * @param posterUrl the movie poster URL
     * @return the created watchlist movie
     */
    public WatchlistMovie create(final String id,
                                 final String title,
                                 final String posterUrl) {
        return new WatchlistMovie(id, title, posterUrl);
    }
}
