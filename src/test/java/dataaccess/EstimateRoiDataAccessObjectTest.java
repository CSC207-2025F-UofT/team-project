package dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.DailyAggregate;
import entities.Stock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link EstimateRoiDataAccessObject}, using a fake API that never goes online.
 */
class EstimateRoiDataAccessObjectTest {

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

  /** Days covering the full requested year, given newest first to check sorting. */
  private static ArrayList<DailyAggregate> fullYear() {
    final LocalDate to = LocalDate.now().minusDays(1);
    final ArrayList<DailyAggregate> days = new ArrayList<>();
    days.add(day(to, 120.0));
    days.add(day(to.minusMonths(6), 110.0));
    days.add(day(to.minusYears(1).plusDays(2), 100.0));
    return days;
  }

  @Test
  void returnsClosingPricesOldestFirst() {
    final EstimateRoiDataAccessObject dao =
            new EstimateRoiDataAccessObject(new FakeApi(fullYear()));

    assertEquals(List.of(100.0, 110.0, 120.0), dao.getHistoricalPrices("NVDA", 1));
  }

  @Test
  void repeatedRequestsUseOneApiCall() {
    final FakeApi api = new FakeApi(fullYear());
    final EstimateRoiDataAccessObject dao = new EstimateRoiDataAccessObject(api);

    dao.getHistoricalPrices("NVDA", 1);
    dao.getHistoricalPrices("NVDA", 1);
    dao.getHistoricalPrices("nvda", 1);

    assertEquals(1, api.calls);
  }

  @Test
  void differentHistoryLengthsAreFetchedSeparately() {
    final FakeApi api = new FakeApi(fullYear());
    final EstimateRoiDataAccessObject dao = new EstimateRoiDataAccessObject(api);

    dao.getHistoricalPrices("NVDA", 1);
    dao.getHistoricalPrices("NVDA", 2);

    assertEquals(2, api.calls);
  }

  @Test
  void emptyApiResultIsReportedAsFailure() {
    final FakeApi api = new FakeApi(new ArrayList<>());
    final EstimateRoiDataAccessObject dao = new EstimateRoiDataAccessObject(api);

    assertThrows(IllegalStateException.class, () -> dao.getHistoricalPrices("NVDA", 1));
  }

  @Test
  void failedRequestIsNotRemembered() {
    final FakeApi api = new FakeApi(new ArrayList<>());
    final EstimateRoiDataAccessObject dao = new EstimateRoiDataAccessObject(api);

    assertThrows(IllegalStateException.class, () -> dao.getHistoricalPrices("NVDA", 1));
    assertThrows(IllegalStateException.class, () -> dao.getHistoricalPrices("NVDA", 1));

    // Each try asks the API again, so the user can retry once the rate limit resets.
    assertEquals(2, api.calls);
  }

  @Test
  void shortHistoryGivesEmptyList() {
    // The stock only has 2 years of data, but 3 years were requested.
    final LocalDate to = LocalDate.now().minusDays(1);
    final ArrayList<DailyAggregate> days = new ArrayList<>();
    days.add(day(to.minusYears(2), 50.0));
    days.add(day(to, 100.0));
    final EstimateRoiDataAccessObject dao = new EstimateRoiDataAccessObject(new FakeApi(days));

    assertTrue(dao.getHistoricalPrices("NVDA", 3).isEmpty());
  }
}
