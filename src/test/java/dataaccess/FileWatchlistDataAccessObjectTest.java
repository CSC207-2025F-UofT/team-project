package dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.Stock;
import entities.Watchlist;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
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
