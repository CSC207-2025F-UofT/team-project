package interfaceadapter.watchlist;

import java.util.Objects;
import usecase.watchlist.AddToWatchlistInputBoundary;
import usecase.watchlist.ListWatchlistInputBoundary;
import usecase.watchlist.RemoveFromWatchlistInputBoundary;
import usecase.watchlist.WatchlistInputData;

/** Sends the screens' watchlist requests to the add, remove and list use cases. */
public class WatchlistController {

  private final AddToWatchlistInputBoundary addInteractor;
  private final RemoveFromWatchlistInputBoundary removeInteractor;
  private final ListWatchlistInputBoundary listInteractor;

  /**
   * Creates the controller.
   *
   * @param addInteractor adds a stock
   * @param removeInteractor removes a stock
   * @param listInteractor loads the list with current prices
   * @throws NullPointerException if any argument is null
   */
  public WatchlistController(
      AddToWatchlistInputBoundary addInteractor,
      RemoveFromWatchlistInputBoundary removeInteractor,
      ListWatchlistInputBoundary listInteractor) {
    this.addInteractor = Objects.requireNonNull(addInteractor, "addInteractor");
    this.removeInteractor = Objects.requireNonNull(removeInteractor, "removeInteractor");
    this.listInteractor = Objects.requireNonNull(listInteractor, "listInteractor");
  }

  /**
   * Adds a stock to the watchlist.
   *
   * @param ticker the stock's ticker
   */
  public void add(String ticker) {
    addInteractor.execute(new WatchlistInputData(ticker));
  }

  /**
   * Removes a stock from the watchlist.
   *
   * @param ticker the stock's ticker
   */
  public void remove(String ticker) {
    removeInteractor.execute(new WatchlistInputData(ticker));
  }

  /** Loads the watchlist with current prices; also what each price refresh calls. */
  public void refresh() {
    listInteractor.execute();
  }
}
