package dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entities.DailyAggregate;
import entities.Stock;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests for {@link CompareTwoStocksDataAccessObject}, using a fake API that never goes online.
 */
class CompareTwoStocksDataAccessObjectTest {
  private static final LocalDate TO = LocalDate.now().minusDays(1);

  @TempDir
  Path tempDir;

  /** A fake API that returns prepared days and counts how often it is called. */
  private static class FakeApi extends ApiStockDataAccessObject {
    private final ArrayList<DailyAggregate> days;
    private int calls;

    FakeApi(ArrayList<DailyAggregate> days) {
      super("test-key");
      this.days = days;
    }

    @Override
    public ArrayList<DailyAggregate> getDailyAggregates(Stock stock, LocalDate from,
                                                        LocalDate to) {
      calls++;
      return new ArrayList<>(days);
    }
  }

  private static DailyAggregate day(LocalDate date, double close) {
    return new DailyAggregate(close, close, close, close, 1000, close,
            date.atStartOfDay().toInstant(ZoneOffset.UTC));
  }

  /** Six months of days, given newest first to check sorting. */
  private static ArrayList<DailyAggregate> sixMonths() {
    final ArrayList<DailyAggregate> days = new ArrayList<>();
    days.add(day(TO, 120.0));
    days.add(day(TO.minusMonths(3), 110.0));
    days.add(day(TO.minusMonths(6), 100.0));
    return days;
  }

  private CompareTwoStocksDataAccessObject dao(FakeApi api) throws IOException {
    return new CompareTwoStocksDataAccessObject(api,
            new FileWatchlistDataAccessObject(tempDir.resolve("watchlist.json").toString()));
  }

  @Test
  void shorterHistoryIsReturnedByDateOldestFirst() throws IOException {
    final NavigableMap<LocalDate, Double> prices =
            dao(new FakeApi(sixMonths())).getDailyPrices("NEW", 1);

    // The stock only has six months, and those prices are still returned.
    assertEquals(List.of(TO.minusMonths(6), TO.minusMonths(3), TO),
            new ArrayList<>(prices.keySet()));
    assertEquals(List.of(100.0, 110.0, 120.0), new ArrayList<>(prices.values()));
  }

  @Test
  void repeatedRequestsUseOneApiCall() throws IOException {
    final FakeApi api = new FakeApi(sixMonths());
    final CompareTwoStocksDataAccessObject dao = dao(api);

    dao.getDailyPrices("NVDA", 1);
    dao.getDailyPrices("nvda", 1);

    assertEquals(1, api.calls);
  }

  @Test
  void emptyApiResponseIsTreatedAsFailure() throws IOException {
    final CompareTwoStocksDataAccessObject dao = dao(new FakeApi(new ArrayList<>()));

    assertThrows(IllegalStateException.class, () -> dao.getDailyPrices("NVDA", 1));
  }
}
