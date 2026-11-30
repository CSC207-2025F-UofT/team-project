package dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.Stock;
import entities.Watchlist;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests that the watchlist file keeps additions and removals after the app is reopened. Each test
 * uses its own uniquely named file in the app's configuration directory and deletes it afterwards,
 * so the real watchlist.json is never touched.
 */
class FileWatchlistDataAccessObjectTest {
  private String fileName;
  private Path file;

  @BeforeEach
  void setUp() throws IOException {
    fileName = "watchlist-test-" + UUID.randomUUID() + ".json";
    file = AppConfigDirectory.resolve(fileName);
  }

  @AfterEach
  void tearDown() throws IOException {
    Files.deleteIfExists(file);
  }

  private static Watchlist watchlistOf(String... tickers) {
    return new Watchlist(Stream.of(tickers).map(Stock::new).collect(Collectors.toList()));
  }

  private static List<String> tickersOf(Watchlist watchlist) {
    return watchlist.getStocks().stream().map(Stock::getTicker).collect(Collectors.toList());
  }

  @Test
  void missingFileReadsAsEmptyWatchlist() throws IOException {
    assertTrue(new FileWatchlistDataAccessObject(fileName).readWatchlist().getStocks().isEmpty());
  }

  @Test
  void savedWatchlistIsReadBackByANewInstance() throws IOException {
    new FileWatchlistDataAccessObject(fileName).saveWatchlist(watchlistOf("AAPL", "MSFT"));

    // A new instance stands in for reopening the application.
    final Watchlist reopened = new FileWatchlistDataAccessObject(fileName).readWatchlist();

    assertEquals(List.of("AAPL", "MSFT"), tickersOf(reopened));
  }

  @Test
  void removedStockStaysRemovedAfterReopening() throws IOException {
    final FileWatchlistDataAccessObject dataAccess = new FileWatchlistDataAccessObject(fileName);
    dataAccess.saveWatchlist(watchlistOf("AAPL", "MSFT", "TSLA"));
    final Watchlist watchlist = dataAccess.readWatchlist();
    watchlist.removeStock(new Stock("MSFT"));
    dataAccess.saveWatchlist(watchlist);

    final Watchlist reopened = new FileWatchlistDataAccessObject(fileName).readWatchlist();

    assertEquals(List.of("AAPL", "TSLA"), tickersOf(reopened));
  }

  @Test
  void updateSavesTheChangeAndReturnsTheNewWatchlist() throws IOException {
    final FileWatchlistDataAccessObject dataAccess = new FileWatchlistDataAccessObject(fileName);
    dataAccess.saveWatchlist(watchlistOf("AAPL"));

    final Watchlist updated = dataAccess.updateWatchlist(w -> w.addStock(new Stock("MSFT")));

    assertEquals(List.of("AAPL", "MSFT"), tickersOf(updated));
    assertEquals(List.of("AAPL", "MSFT"),
        tickersOf(new FileWatchlistDataAccessObject(fileName).readWatchlist()));
  }

  @Test
  void updateThatChangesNothingDoesNotCreateTheFile() throws IOException {
    final Watchlist updated = new FileWatchlistDataAccessObject(fileName)
        .updateWatchlist(w -> w.removeStock(new Stock("AAPL")));

    assertTrue(updated.getStocks().isEmpty());
    assertFalse(Files.exists(file));
  }

  @Test
  void concurrentAddAndRemoveBothSurvive() throws Exception {
    final FileWatchlistDataAccessObject dataAccess = new FileWatchlistDataAccessObject(fileName);
    dataAccess.saveWatchlist(watchlistOf("AAPL", "MSFT"));
    // Both changes read the watchlist, then wait for each other before saving: without the lock,
    // whichever saved second would undo the other's change.
    final CyclicBarrier bothRead = new CyclicBarrier(2);
    final ExecutorService executor = Executors.newFixedThreadPool(2);
    try {
      final Future<Watchlist> add = executor.submit(() -> dataAccess.updateWatchlist(w -> {
        awaitQuietly(bothRead);
        return w.addStock(new Stock("TSLA"));
      }));
      final Future<Watchlist> remove = executor.submit(() -> dataAccess.updateWatchlist(w -> {
        awaitQuietly(bothRead);
        return w.removeStock(new Stock("AAPL"));
      }));
      add.get(10, TimeUnit.SECONDS);
      remove.get(10, TimeUnit.SECONDS);
    } finally {
      executor.shutdownNow();
    }

    assertEquals(List.of("MSFT", "TSLA"),
        tickersOf(new FileWatchlistDataAccessObject(fileName).readWatchlist()));
  }

  /**
   * Waits briefly for the other thread. With the lock in place the other thread is blocked
   * outside its update, so this times out and the update carries on alone.
   */
  private static void awaitQuietly(CyclicBarrier barrier) {
    try {
      barrier.await(200, TimeUnit.MILLISECONDS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    } catch (BrokenBarrierException | TimeoutException e) {
      // Expected when the updates are correctly run one at a time.
    }
  }

  @Test
  void saveLeavesNoTemporaryFilesBehind() throws IOException {
    new FileWatchlistDataAccessObject(fileName).saveWatchlist(watchlistOf("AAPL"));

    try (Stream<Path> files = Files.list(file.getParent())) {
      assertTrue(files.noneMatch(path -> path.getFileName().toString().endsWith(".tmp")));
    }
  }

  @Test
  void corruptFileIsReportedAsReadFailure() throws IOException {
    Files.writeString(file, "not json");

    assertThrows(IOException.class,
        () -> new FileWatchlistDataAccessObject(fileName).readWatchlist());
  }
}
