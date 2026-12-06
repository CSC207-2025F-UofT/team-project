package usecase.watchlist;

import java.util.List;
import java.util.Objects;

/**
 * The watchlist with current prices, oldest first.
 *
 * @param items one per stock on the list
 * @param message what changed, ready to show, or {@code null} if this was only a load
 */
public record WatchlistOutputData(List<WatchlistItem> items, String message) {

  /**
   * Creates the output.
   *
   * @throws NullPointerException if {@code items} is null
   */
  public WatchlistOutputData {
    items = List.copyOf(Objects.requireNonNull(items, "items"));
  }
}
