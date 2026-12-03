package use_case.DisplayWatchlist;

/**
 * Input data for the Display Watchlist use case.
 */
public class DisplayWatchlistInputData {

    private final String username;

    public DisplayWatchlistInputData(String username) {
        this.username = username;
    }

    /**
     * Return the username whose watchlist should be loaded.
     */
    public String getUsername() {
        return username;
    }
}
