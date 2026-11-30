package usecase.addtowatchlist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import entities.Stock;
import entities.Watchlist;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link AddToWatchlistInteractor}.
 */
class AddToWatchlistInteractorTest {

  /** An in-memory watchlist store that can be told to fail reading or saving. */
  private static class FakeWatchlistDataAccess implements AddToWatchlistWatchlistDataAccessInterface {
    private List<String> savedTickers;
    private boolean failRead;
    private boolean failSave;
    private int saveCount;

    FakeWatchlistDataAccess(String... tickers) {
      savedTickers = List.of(tickers);
    }

    @Override
    public Watchlist readWatchlist() throws IOException {
      if (failRead) {
        throw new IOException("disk unavailable");
      }
      List<Stock> stocks = new ArrayList<>();
      for (String ticker : savedTickers) {
        stocks.add(new Stock(ticker));
      }
      return new Watchlist(stocks);
    }

    @Override
    public Watchlist updateWatchlist(Predicate<Watchlist> change) throws IOException {
      Watchlist watchlist = readWatchlist();
      if (change.test(watchlist)) {
        saveWatchlist(watchlist);
      }
      return watchlist;
    }

    private void saveWatchlist(Watchlist watchlist) throws IOException {
      saveCount++;
      if (failSave) {
        throw new IOException("disk full");
      }
      savedTickers = watchlist.getStocks().stream()
              .map(Stock::getTicker)
              .collect(Collectors.toList());
    }
  }

  /** A fake market data provider that returns fixed results, or fails if results is null. */
  private static class FakeStockDataAccess implements AddToWatchlistStockDataAccessInterface {
    private final List<StockSearchResult> results;
    private String requestedQuery;

    FakeStockDataAccess(List<StockSearchResult> results) {
      this.results = results;
    }

    @Override
    public List<StockSearchResult> searchStocks(String query) throws IOException {
      requestedQuery = query;
      if (results == null) {
        throw new IOException("provider unavailable");
      }
      return results;
    }
  }

  /** A fake presenter that records what the interactor sent it. */
  private static class FakePresenter implements AddToWatchlistOutputBoundary {
    private AddToWatchlistSearchOutputData searchSuccess;
    private String searchError;
    private AddToWatchlistOutputData addSuccess;
    private String addError;

    @Override
    public void prepareSearchSuccessView(AddToWatchlistSearchOutputData outputData) {
      searchSuccess = outputData;
    }

    @Override
    public void prepareSearchFailView(String errorMessage) {
      searchError = errorMessage;
    }

    @Override
    public void prepareAddSuccessView(AddToWatchlistOutputData outputData) {
      addSuccess = outputData;
    }

    @Override
    public void prepareAddFailView(String errorMessage) {
      addError = errorMessage;
    }
  }

  private static StockSearchResult result(String ticker) {
    return new StockSearchResult(ticker, ticker + " Inc.", "XNAS");
  }

  private static List<String> tickersOf(List<StockSearchResult> results) {
    return results.stream().map(StockSearchResult::getTicker).collect(Collectors.toList());
  }

  private static FakePresenter search(FakeWatchlistDataAccess watchlist,
                                      FakeStockDataAccess stocks, String query) {
    final FakePresenter presenter = new FakePresenter();
    new AddToWatchlistInteractor(watchlist, stocks, presenter)
            .search(new AddToWatchlistSearchInputData(query));
    return presenter;
  }

  private static FakePresenter add(FakeWatchlistDataAccess watchlist, String ticker) {
    final FakePresenter presenter = new FakePresenter();
    new AddToWatchlistInteractor(watchlist, new FakeStockDataAccess(List.of()), presenter)
            .addToWatchlist(new AddToWatchlistInputData(ticker));
    return presenter;
  }

  // Search

  @Test
  void searchShowsResultsWithExactTickerMatchFirst() {
    final FakeStockDataAccess stocks = new FakeStockDataAccess(
            List.of(result("FB"), result("FDX"), result("F"), result("AFL")));

    final FakePresenter presenter = search(new FakeWatchlistDataAccess(), stocks, "f");

    assertNull(presenter.searchError);
    assertEquals(List.of("F", "FB", "FDX", "AFL"), tickersOf(presenter.searchSuccess.getResults()));
  }

  @Test
  void searchResultsKeepProviderDetails() {
    final FakeStockDataAccess stocks = new FakeStockDataAccess(
            List.of(new StockSearchResult("AAPL", "Apple Inc.", "XNAS")));

    final FakePresenter presenter = search(new FakeWatchlistDataAccess(), stocks, "AAPL");

    final StockSearchResult shown = presenter.searchSuccess.getResults().get(0);
    assertEquals("AAPL", shown.getTicker());
    assertEquals("Apple Inc.", shown.getCompanyName());
    assertEquals("XNAS", shown.getExchange());
  }

  @Test
  void searchQueryIsTrimmed() {
    final FakeStockDataAccess stocks = new FakeStockDataAccess(List.of(result("AAPL")));

    final FakePresenter presenter = search(new FakeWatchlistDataAccess(), stocks, "  apple  ");

    assertEquals("apple", stocks.requestedQuery);
    assertEquals("apple", presenter.searchSuccess.getQuery());
  }

  @Test
  void searchReportsWhichStocksAreAlreadyInTheWatchlist() {
    final FakeStockDataAccess stocks = new FakeStockDataAccess(List.of(result("AAPL")));

    final FakePresenter presenter =
            search(new FakeWatchlistDataAccess("AAPL", "MSFT"), stocks, "AAPL");

    assertEquals(List.of("AAPL", "MSFT"), presenter.searchSuccess.getWatchlistTickers());
  }

  @Test
  void searchStillSucceedsWhenWatchlistCannotBeRead() {
    final FakeWatchlistDataAccess watchlist = new FakeWatchlistDataAccess("AAPL");
    watchlist.failRead = true;
    final FakeStockDataAccess stocks = new FakeStockDataAccess(List.of(result("AAPL")));

    final FakePresenter presenter = search(watchlist, stocks, "AAPL");

    assertNull(presenter.searchError);
    assertEquals(List.of(), presenter.searchSuccess.getWatchlistTickers());
  }

  @Test
  void searchWithNoMatchesExplainsWhy() {
    final FakeStockDataAccess stocks = new FakeStockDataAccess(List.of());

    final FakePresenter presenter = search(new FakeWatchlistDataAccess(), stocks, " zzzz ");

    assertNull(presenter.searchSuccess);
    assertEquals("No stocks were found matching \"zzzz\".", presenter.searchError);
  }

  @Test
  void searchProviderFailureAsksUserToRetry() {
    final FakePresenter presenter =
            search(new FakeWatchlistDataAccess(), new FakeStockDataAccess(null), "AAPL");

    assertNull(presenter.searchSuccess);
    assertEquals("The search could not be completed. Please try again.", presenter.searchError);
  }

  @Test
  void blankSearchIsRejectedWithoutCallingProvider() {
    final FakeStockDataAccess stocks = new FakeStockDataAccess(List.of(result("AAPL")));

    final FakePresenter presenter = search(new FakeWatchlistDataAccess(), stocks, "   ");

    assertNull(presenter.searchSuccess);
    assertEquals("Enter a ticker symbol or company name to search.", presenter.searchError);
    assertNull(stocks.requestedQuery);
  }

  @Test
  void nullSearchIsRejected() {
    final FakePresenter presenter = search(new FakeWatchlistDataAccess(),
            new FakeStockDataAccess(List.of(result("AAPL"))), null);

    assertNull(presenter.searchSuccess);
    assertEquals("Enter a ticker symbol or company name to search.", presenter.searchError);
  }

  // Add

  @Test
  void addedStockIsSavedAtTheEndOfTheWatchlist() {
    final FakeWatchlistDataAccess watchlist = new FakeWatchlistDataAccess("AAPL");

    final FakePresenter presenter = add(watchlist, "MSFT");

    assertNull(presenter.addError);
    assertEquals("MSFT", presenter.addSuccess.getAddedTicker());
    assertEquals(List.of("AAPL", "MSFT"), presenter.addSuccess.getWatchlistTickers());
    assertEquals(List.of("AAPL", "MSFT"), watchlist.savedTickers);
  }

  @Test
  void addTickerIsTrimmedAndUppercased() {
    final FakeWatchlistDataAccess watchlist = new FakeWatchlistDataAccess();

    final FakePresenter presenter = add(watchlist, " msft ");

    assertEquals("MSFT", presenter.addSuccess.getAddedTicker());
    assertEquals(List.of("MSFT"), watchlist.savedTickers);
  }

  @Test
  void addingDuplicateStockIsRejectedWithoutSaving() {
    final FakeWatchlistDataAccess watchlist = new FakeWatchlistDataAccess("AAPL");

    final FakePresenter presenter = add(watchlist, "aapl");

    assertNull(presenter.addSuccess);
    assertEquals("AAPL is already in your watchlist.", presenter.addError);
    assertEquals(0, watchlist.saveCount);
  }

  @Test
  void addSaveFailureLeavesWatchlistUnchangedAndAsksUserToRetry() {
    final FakeWatchlistDataAccess watchlist = new FakeWatchlistDataAccess("AAPL");
    watchlist.failSave = true;

    final FakePresenter presenter = add(watchlist, "MSFT");

    assertNull(presenter.addSuccess);
    assertEquals("MSFT was not added to your watchlist. Please try again.", presenter.addError);
    assertEquals(List.of("AAPL"), watchlist.savedTickers);
  }

  @Test
  void addReadFailureIsReportedWithoutSaving() {
    final FakeWatchlistDataAccess watchlist = new FakeWatchlistDataAccess("AAPL");
    watchlist.failRead = true;

    final FakePresenter presenter = add(watchlist, "MSFT");

    assertNull(presenter.addSuccess);
    assertEquals("MSFT was not added to your watchlist. Please try again.", presenter.addError);
    assertEquals(0, watchlist.saveCount);
  }

  @Test
  void blankAddIsRejected() {
    final FakeWatchlistDataAccess watchlist = new FakeWatchlistDataAccess();

    final FakePresenter presenter = add(watchlist, " ");

    assertNull(presenter.addSuccess);
    assertEquals("Choose a stock from the search results to add.", presenter.addError);
    assertEquals(0, watchlist.saveCount);
  }

  @Test
  void nullAddIsRejected() {
    final FakePresenter presenter = add(new FakeWatchlistDataAccess(), null);

    assertNull(presenter.addSuccess);
    assertEquals("Choose a stock from the search results to add.", presenter.addError);
  }
}
