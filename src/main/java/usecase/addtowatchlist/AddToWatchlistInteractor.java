package usecase.addtowatchlist;

import entities.Stock;
import entities.Watchlist;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * The Add To Watchlist Interactor.
 */
public class AddToWatchlistInteractor implements AddToWatchlistInputBoundary {
  private final AddToWatchlistWatchlistDataAccessInterface watchlistDataAccessObject;
  private final AddToWatchlistStockDataAccessInterface stockDataAccessObject;
  private final AddToWatchlistOutputBoundary presenter;

  /**
   * Creates a new AddToWatchlistInteractor.
   *
   * @param watchlistDataAccessInterface Data access object for the saved watchlist
   * @param stockDataAccessInterface Data access object used to search for stocks
   * @param outputBoundary The presenter
   */
  public AddToWatchlistInteractor(
          AddToWatchlistWatchlistDataAccessInterface watchlistDataAccessInterface,
          AddToWatchlistStockDataAccessInterface stockDataAccessInterface,
          AddToWatchlistOutputBoundary outputBoundary) {
    this.watchlistDataAccessObject = watchlistDataAccessInterface;
    this.stockDataAccessObject = stockDataAccessInterface;
    this.presenter = outputBoundary;
  }

  @Override
  public void search(AddToWatchlistSearchInputData inputData) {
    String rawQuery = inputData.getQuery();
    if (rawQuery == null || rawQuery.isBlank()) {
      presenter.prepareSearchFailView("Enter a ticker symbol or company name to search.");
      return;
    }
    String query = rawQuery.strip();

    List<StockSearchResult> results;
    try {
      results = stockDataAccessObject.searchStocks(query);
    } catch (IOException e) {
      presenter.prepareSearchFailView("The search could not be completed. Please try again.");
      return;
    }

    if (results.isEmpty()) {
      presenter.prepareSearchFailView("No stocks were found matching \"" + query + "\".");
      return;
    }
    presenter.prepareSearchSuccessView(new AddToWatchlistSearchOutputData(
            query, exactTickerMatchFirst(results, query), readWatchlistTickers()));
  }

  /**
   * Reads the current watchlist so the results can show which stocks are already in it. The
   * watchlist may have changed elsewhere (for example, a stock was removed) since the last search.
   */
  private List<String> readWatchlistTickers() {
    try {
      return toTickers(watchlistDataAccessObject.readWatchlist());
    } catch (IOException e) {
      // Not knowing is harmless: adding a stock that is already present is reported as such.
      return List.of();
    }
  }

  private static List<String> toTickers(Watchlist watchlist) {
    return watchlist.getStocks().stream()
            .map(Stock::getTicker)
            .collect(Collectors.toList());
  }

  @Override
  public void addToWatchlist(AddToWatchlistInputData inputData) {
    String rawTicker = inputData.getTicker();
    if (rawTicker == null || rawTicker.isBlank()) {
      presenter.prepareAddFailView("Choose a stock from the search results to add.");
      return;
    }
    Stock stock = new Stock(normalizeTicker(rawTicker));
    String notAdded = stock.getTicker() + " was not added to your watchlist. Please try again.";

    // The stock is added inside the DAO's update, so a removal running at the same time cannot be
    // undone by this save, nor this addition by the removal's save.
    AtomicBoolean added = new AtomicBoolean();
    Watchlist watchlist;
    try {
      watchlist = watchlistDataAccessObject.updateWatchlist(current -> {
        added.set(current.addStock(stock));
        return added.get();
      });
    } catch (IOException e) {
      // A failed save leaves the saved watchlist untouched, so nothing needs rolling back.
      presenter.prepareAddFailView(notAdded);
      return;
    }

    if (!added.get()) {
      presenter.prepareAddFailView(stock.getTicker() + " is already in your watchlist.");
      return;
    }

    presenter.prepareAddSuccessView(
            new AddToWatchlistOutputData(stock.getTicker(), toTickers(watchlist)));
  }

  /**
   * Moves the result whose ticker is exactly the query to the front, so that searching "F"
   * shows Ford before every other company containing the letter F.
   */
  private static List<StockSearchResult> exactTickerMatchFirst(List<StockSearchResult> results,
                                                               String query) {
    String normalizedQuery = normalizeTicker(query);
    List<StockSearchResult> sorted = new ArrayList<>(results);
    sorted.sort(Comparator.comparing(
            result -> !normalizeTicker(result.getTicker()).equals(normalizedQuery)));
    return sorted;
  }

  private static String normalizeTicker(String ticker) {
    return ticker.strip().toUpperCase(Locale.ROOT);
  }
}
