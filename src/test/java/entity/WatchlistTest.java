package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class WatchlistTest {

  @Test
  void add_newTicker_addsItAtTheEnd() {
    Watchlist watchlist = new Watchlist();

    assertEquals(Watchlist.AddResult.ADDED, watchlist.add("AAPL"));
    assertEquals(Watchlist.AddResult.ADDED, watchlist.add("MSFT"));

    assertEquals(List.of("AAPL", "MSFT"), watchlist.tickers());
  }

  @Test
  void add_lowerCaseWithSpaces_storesUpperCase() {
    Watchlist watchlist = new Watchlist();

    watchlist.add("  aapl ");

    assertEquals(List.of("AAPL"), watchlist.tickers());
  }

  @Test
  void add_duplicate_isRefusedWhateverTheCase() {
    Watchlist watchlist = new Watchlist(List.of("AAPL"));

    assertEquals(Watchlist.AddResult.ALREADY_ON, watchlist.add("AAPL"));
    assertEquals(Watchlist.AddResult.ALREADY_ON, watchlist.add("aapl"));

    assertEquals(List.of("AAPL"), watchlist.tickers());
  }

  @Test
  void add_fiftiethTicker_isAdded() {
    Watchlist watchlist = new Watchlist(tickers(49));

    assertEquals(Watchlist.AddResult.ADDED, watchlist.add("LAST"));

    assertEquals(50, watchlist.tickers().size());
  }

  @Test
  void add_fiftyFirstTicker_isRefused() {
    Watchlist watchlist = new Watchlist(tickers(Watchlist.MAX_SIZE));

    assertEquals(Watchlist.AddResult.FULL, watchlist.add("ONEMORE"));

    assertEquals(Watchlist.MAX_SIZE, watchlist.tickers().size());
    assertFalse(watchlist.contains("ONEMORE"));
  }

  @Test
  void add_duplicateOnFullList_saysAlreadyOn() {
    Watchlist watchlist = new Watchlist(tickers(Watchlist.MAX_SIZE));

    assertEquals(Watchlist.AddResult.ALREADY_ON, watchlist.add("T1"));
  }

  @Test
  void add_blankOrNull_throws() {
    Watchlist watchlist = new Watchlist();

    assertThrows(IllegalArgumentException.class, () -> watchlist.add(" "));
    assertThrows(IllegalArgumentException.class, () -> watchlist.add(null));
  }

  @Test
  void remove_onList_removesItAndKeepsTheOrder() {
    Watchlist watchlist = new Watchlist(List.of("AAPL", "MSFT", "GOOGL"));

    assertTrue(watchlist.remove("msft"));

    assertEquals(List.of("AAPL", "GOOGL"), watchlist.tickers());
  }

  @Test
  void remove_notOnList_returnsFalse() {
    Watchlist watchlist = new Watchlist(List.of("AAPL"));

    assertFalse(watchlist.remove("MSFT"));
    assertEquals(List.of("AAPL"), watchlist.tickers());
  }

  @Test
  void remove_fromFullList_makesRoomForAnother() {
    Watchlist watchlist = new Watchlist(tickers(Watchlist.MAX_SIZE));

    watchlist.remove("T1");

    assertEquals(Watchlist.AddResult.ADDED, watchlist.add("NEW"));
  }

  @Test
  void constructor_duplicatesOrTooMany_throws() {
    assertThrows(IllegalArgumentException.class,
        () -> new Watchlist(List.of("AAPL", "aapl")));
    assertThrows(IllegalArgumentException.class,
        () -> new Watchlist(tickers(Watchlist.MAX_SIZE + 1)));
  }

  @Test
  void tickers_returnedList_cantChangeTheWatchlist() {
    Watchlist watchlist = new Watchlist(List.of("AAPL"));

    assertThrows(UnsupportedOperationException.class, () -> watchlist.tickers().add("MSFT"));
  }

  /** T1, T2, ... Tn. */
  private static List<String> tickers(int count) {
    List<String> tickers = new ArrayList<>();
    for (int i = 1; i <= count; i++) {
      tickers.add("T" + i);
    }
    return tickers;
  }
}
