package use_case.ManageWatchlist;

import entities.WatchlistMovie;

/**
 * Data access interface for the Manage Watchlist use case.
 */
public interface ManageWatchlistDataAccessInterface {

    /**
     * Checks whether the movie is already in the user's watchlist.
     *
     * @param username the username
     * @param movieId the movie ID
     * @return true if the movie is already in the watchlist
     */
    boolean isInWatchlist(String username, String movieId);

    /**
     * Adds a movie to the user's watchlist and saves it permanently.
     *
     * @param username the user
     * @param movie the movie to save
     */
    void addToWatchlist(String username, WatchlistMovie movie);

    /**
     * Removes a movie from the user's watchlist
     * and saves the change permanently.
     *
     * @param username the user
     * @param movieId the ID of the movie to remove
     */
    void removeFromWatchlist(String username, String movieId);
}
