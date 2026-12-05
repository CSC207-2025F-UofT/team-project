package usecase.watchlist;

import entity.Watchlist;

/**
 * Where each user's watchlist is kept. The in-memory and SQLite data stores both implement
 * it; the SQLite one keeps it after the app closes.
 */
public interface WatchlistDataAccessInterface {

  /**
   * Returns a user's watchlist.
   *
   * @param userId the id of the user
   * @return the user's watchlist, empty if they never added anything
   */
  Watchlist findWatchlist(String userId);

  /**
   * Replaces a user's saved watchlist with this one, all-or-nothing.
   *
   * @param userId the id of the user
   * @param watchlist the watchlist to keep
   */
  void saveWatchlist(String userId, Watchlist watchlist);
}
