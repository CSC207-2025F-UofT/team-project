package usecase.removefromwatchlist;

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
 * Tests for {@link RemoveFromWatchlistInteractor}.
 */
class RemoveFromWatchlistInteractorTest {

  /** An in-memory watchlist store that can be told to fail reading or saving. */
  private static class FakeWatchlistDataAccess implements RemoveFromWatchlistDataAccessInterface {
    private List<String> savedTickers;
    private boolean failRead;
    private boolean failSave;
    private int readCount;
    private int saveCount;

    FakeWatchlistDataAccess(String... tickers) {
      savedTickers = List.of(tickers);
    }

    @Override
    public Watchlist updateWatchlist(Predicate<Watchlist> change) throws IOException {
      Watchlist watchlist = readWatchlist();
      if (change.test(watchlist)) {
        saveWatchlist(watchlist);
      }
      return watchlist;
    }

    private Watchlist readWatchlist() throws IOException {
      readCount++;
      if (failRead) {
        throw new IOException("disk unavailable");
      }
      List<Stock> stocks = new ArrayList<>();
      for (String ticker : savedTickers) {
        stocks.add(new Stock(ticker));
      }
      return new Watchlist(stocks);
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

  /** A fake presenter that records what the interactor sent it. */
  private static class FakePresenter implements RemoveFromWatchlistOutputBoundary {
    private RemoveFromWatchlistOutputData success;
    private String error;

    @Override
    public void prepareSuccessView(RemoveFromWatchlistOutputData outputData) {
      success = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      error = errorMessage;
    }
  }

  private static FakePresenter remove(FakeWatchlistDataAccess dataAccess, String ticker) {
    final FakePresenter presenter = new FakePresenter();
    new RemoveFromWatchlistInteractor(dataAccess, presenter)
            .execute(new RemoveFromWatchlistInputData(ticker));
    return presenter;
  }

  @Test
  void removedStockIsSavedOutOfTheWatchlistAndShown() {
    final FakeWatchlistDataAccess dataAccess = new FakeWatchlistDataAccess("AAPL", "MSFT", "TSLA");

    final FakePresenter presenter = remove(dataAccess, "MSFT");

    assertNull(presenter.error);
    assertEquals("MSFT", presenter.success.getRemovedTicker());
    assertEquals(List.of("AAPL", "TSLA"), presenter.success.getWatchlistTickers());
    assertEquals(List.of("AAPL", "TSLA"), dataAccess.savedTickers);
    assertEquals(1, dataAccess.saveCount);
  }

  @Test
  void tickerIsTrimmedAndUppercasedBeforeRemoving() {
    final FakeWatchlistDataAccess dataAccess = new FakeWatchlistDataAccess("AAPL", "MSFT");

    final FakePresenter presenter = remove(dataAccess, "  msft ");

    assertNull(presenter.error);
    assertEquals("MSFT", presenter.success.getRemovedTicker());
    assertEquals(List.of("AAPL"), dataAccess.savedTickers);
  }

  @Test
  void removingTheLastStockLeavesAnEmptyWatchlist() {
    final FakeWatchlistDataAccess dataAccess = new FakeWatchlistDataAccess("AAPL");

    final FakePresenter presenter = remove(dataAccess, "AAPL");

    assertNull(presenter.error);
    assertEquals(List.of(), presenter.success.getWatchlistTickers());
    assertEquals(List.of(), dataAccess.savedTickers);
  }

  @Test
  void saveFailureLeavesWatchlistUnchangedAndAsksUserToRetry() {
    final FakeWatchlistDataAccess dataAccess = new FakeWatchlistDataAccess("AAPL", "MSFT");
    dataAccess.failSave = true;

    final FakePresenter presenter = remove(dataAccess, "MSFT");

    assertNull(presenter.success);
    assertEquals("MSFT was not removed from your watchlist. Please try again.", presenter.error);
    assertEquals(List.of("AAPL", "MSFT"), dataAccess.savedTickers);
  }

  @Test
  void readFailureIsReportedWithoutSaving() {
    final FakeWatchlistDataAccess dataAccess = new FakeWatchlistDataAccess("AAPL");
    dataAccess.failRead = true;

    final FakePresenter presenter = remove(dataAccess, "AAPL");

    assertNull(presenter.success);
    assertEquals("AAPL was not removed from your watchlist. Please try again.", presenter.error);
    assertEquals(0, dataAccess.saveCount);
  }

  @Test
  void stockAlreadyMissingShowsCurrentWatchlistWithoutSaving() {
    final FakeWatchlistDataAccess dataAccess = new FakeWatchlistDataAccess("AAPL", "TSLA");

    final FakePresenter presenter = remove(dataAccess, "MSFT");

    assertNull(presenter.error);
    assertEquals("MSFT", presenter.success.getRemovedTicker());
    assertEquals(List.of("AAPL", "TSLA"), presenter.success.getWatchlistTickers());
    assertEquals(0, dataAccess.saveCount);
  }

  @Test
  void blankTickerIsRejectedWithoutReadingTheWatchlist() {
    final FakeWatchlistDataAccess dataAccess = new FakeWatchlistDataAccess("AAPL");

    final FakePresenter presenter = remove(dataAccess, "   ");

    assertNull(presenter.success);
    assertEquals("Choose a stock from your watchlist to remove.", presenter.error);
    assertEquals(0, dataAccess.readCount);
  }

  @Test
  void nullTickerIsRejected() {
    final FakeWatchlistDataAccess dataAccess = new FakeWatchlistDataAccess("AAPL");

    final FakePresenter presenter = remove(dataAccess, null);

    assertNull(presenter.success);
    assertEquals("Choose a stock from your watchlist to remove.", presenter.error);
    assertEquals(List.of("AAPL"), dataAccess.savedTickers);
  }
}
