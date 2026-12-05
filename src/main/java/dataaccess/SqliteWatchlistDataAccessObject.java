package dataaccess;

import entity.Watchlist;
import java.util.Objects;
import usecase.watchlist.WatchlistDataAccessInterface;

/** Keeps each user's watchlist in SQLite, so it is still there after the app restarts. */
public class SqliteWatchlistDataAccessObject implements WatchlistDataAccessInterface {

  private final SqliteDatabase database;
  private final WatchlistTable watchlist = new WatchlistTable();

  /**
   * Creates the data access object.
   *
   * @param database where everything is kept
   * @throws NullPointerException if {@code database} is null
   */
  public SqliteWatchlistDataAccessObject(SqliteDatabase database) {
    this.database = Objects.requireNonNull(database, "database");
  }

  /**
   * Returns a user's watchlist.
   *
   * @param userId the id of the user
   * @return the user's watchlist, empty if they never added anything
   * @throws DatabaseException if the database fails
   */
  @Override
  public Watchlist findWatchlist(String userId) {
    return new Watchlist(database.read(connection -> watchlist.findTickers(connection, userId)));
  }

  /**
   * Replaces a user's saved watchlist in one transaction.
   *
   * @param userId the id of the user, who must exist
   * @param list the watchlist to keep
   * @throws DatabaseException if the database fails; the old list is kept
   */
  @Override
  public void saveWatchlist(String userId, Watchlist list) {
    database.inTransaction(
        connection -> watchlist.replaceTickers(connection, userId, list.tickers()));
  }
}
