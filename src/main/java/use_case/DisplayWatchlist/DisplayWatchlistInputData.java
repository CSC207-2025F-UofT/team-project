package use_case.DisplayWatchlist;

/**
 * Input data for the Display Watchlist use case.
 */
public final class DisplayWatchlistInputData {

    /** The username whose watchlist should be loaded. */
    private final String username;

    /**
     * Creates the input data for displaying the watchlist.
     *
     * @param user the username
     */
    public DisplayWatchlistInputData(final String user) {
        this.username = user;
    }

    /**
     * Returns the username whose watchlist should be loaded.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }
}
