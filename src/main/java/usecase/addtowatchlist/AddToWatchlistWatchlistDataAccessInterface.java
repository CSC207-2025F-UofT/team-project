package usecase.addtowatchlist;

import entities.Watchlist;
import java.io.IOException;
import java.util.function.Predicate;

/**
 * The watchlist DAO interface for the Add To Watchlist Use Case.
 */
public interface AddToWatchlistWatchlistDataAccessInterface {
  /**
   * Loads the saved watchlist.
   *
   * @return The saved watchlist, or an empty watchlist if none has been saved yet
   * @throws IOException If the watchlist cannot be read
   */
  Watchlist readWatchlist() throws IOException;

  /**
   * Reads the saved watchlist, applies a change to it and saves the result as one step: no other
   * change to the watchlist can happen between the read and the save, so concurrent changes are
   * never lost.
   *
   * @param change Changes the watchlist it is given and returns whether anything changed; the
   *     watchlist is saved only if it returns true
   * @return The watchlist after the change
   * @throws IOException If the watchlist cannot be read or saved. If saving fails, the previously
   *     saved watchlist is left as it was.
   */
  Watchlist updateWatchlist(Predicate<Watchlist> change) throws IOException;
}
