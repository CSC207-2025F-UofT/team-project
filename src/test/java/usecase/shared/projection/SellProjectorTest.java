package usecase.shared.projection;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entities.DailyAggregate;
import entities.GrowthStats;
import entities.RiskProfile;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import testutil.PriceHistories;

class SellProjectorTest {
  private static final double EPS = 1e-9;
  private static final ZoneId NEW_YORK = ZoneId.of("America/New_York");
  private static final RiskProfile PROFILE = new RiskProfile(0.05, 100);

  private StubStrategy strategy;
  private SellProjector projector;

  @BeforeEach
  void setUp() {
    strategy = new StubStrategy();
    projector = new SellProjector(strategy);
  }

  /**
   * History whose last close is the given number of days after Monday 2026-01-05. It starts a
   * week before that Monday so there is always enough data for growth stats.
   */
  private static List<DailyAggregate> historyEndingDaysAfterMonday(int daysAfterMonday) {
    Instant weekBefore = PriceHistories.DEFAULT_START.minus(Duration.ofDays(7));
    return PriceHistories.withFactors(weekBefore, daysAfterMonday + 8, 1.01);
  }

  private LocalDate sellDateFor(int holdPeriod, List<DailyAggregate> history) {
    strategy.result = new SellEstimate(holdPeriod, 0, 100, 1, 0, true);
    return projector.project(NEW_YORK, history, 1000, 100, PROFILE).getSellDate();
  }

  // Validation tests

  @Test
  void amountBelowPurchasePriceThrows() {
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
        () -> projector.project(NEW_YORK, PriceHistories.growing(10), 99.99, 100, PROFILE));

    assertEquals("Amount must be at least the price of one share ($100.00)", e.getMessage());
    assertFalse(strategy.called);
  }

  @Test
  void amountBelowPurchasePriceThrowsEvenIfCurrentPriceIsLower() {
    assertThrows(IllegalArgumentException.class,
        () -> projector.project(NEW_YORK, PriceHistories.growing(10), 99.99, 100, 50, PROFILE));
    assertFalse(strategy.called);
  }

  @Test
  void amountEqualToPurchasePriceIsAllowed() {
    assertDoesNotThrow(
        () -> projector.project(NEW_YORK, PriceHistories.growing(10), 100, 100, PROFILE));
  }

  @Test
  void historyTooShortForGrowthStatsThrows() {
    assertThrows(IllegalArgumentException.class,
        () -> projector.project(NEW_YORK, PriceHistories.growing(1), 1000, 100, PROFILE));
  }

  // Strategy input and output tests

  @Test
  void passesInputsAndHistoryStatsToStrategy() {
    List<DailyAggregate> history = PriceHistories.growing(10);

    projector.project(NEW_YORK, history, 1000, 100, 95, PROFILE);

    assertEquals(1000, strategy.amount, EPS);
    assertEquals(100, strategy.purchasePrice, EPS);
    assertEquals(95, strategy.currentPrice, EPS);
    assertSame(PROFILE, strategy.profile);
    GrowthStats expected = new GrowthStats(history);
    assertEquals(expected.getAverageDailyReturn(), strategy.stats.getAverageDailyReturn(), EPS);
    assertEquals(expected.getVolatility(), strategy.stats.getVolatility(), EPS);
  }

  @Test
  void singlePriceOverloadUsesStartPriceAsPurchaseAndCurrentPrice() {
    SellProjection projection = projector.project(NEW_YORK, PriceHistories.growing(10), 1000,
        120, PROFILE);

    assertEquals(120, strategy.purchasePrice, EPS);
    assertEquals(120, strategy.currentPrice, EPS);
    assertEquals(120, projection.getStartPrice(), EPS);
    assertEquals(120, projection.getCurrentPrice(), EPS);
  }

  @Test
  void projectionCarriesPricesAndStrategyEstimate() {
    SellProjection projection = projector.project(NEW_YORK, PriceHistories.growing(10), 1000,
        100, 90, PROFILE);

    assertEquals(100, projection.getStartPrice(), EPS);
    assertEquals(90, projection.getCurrentPrice(), EPS);
    assertSame(strategy.result, projection.getEstimate());
  }

  // Price range tests

  @Test
  void priceRangeIsOneStandardDeviationOfLogReturn() {
    strategy.result = new SellEstimate(10, 0.2, 150, 6, 300, true);

    SellProjection projection = projector.project(NEW_YORK, PriceHistories.growing(10), 1000,
        100, PROFILE);

    assertEquals(150 * Math.exp(-0.2), projection.getSellPriceLow(), EPS);
    assertEquals(150 * Math.exp(0.2), projection.getSellPriceHigh(), EPS);
  }

  @Test
  void zeroErrorGivesEmptyPriceRange() {
    strategy.result = new SellEstimate(10, 0, 150, 6, 300, true);

    SellProjection projection = projector.project(NEW_YORK, PriceHistories.growing(10), 1000,
        100, PROFILE);

    assertEquals(150, projection.getSellPriceLow(), EPS);
    assertEquals(150, projection.getSellPriceHigh(), EPS);
  }

  // Sell date tests

  @Test
  void zeroHoldPeriodSellsOnLastTradingDay() {
    // Last close is Friday 2026-01-09
    assertEquals(LocalDate.of(2026, 1, 9), sellDateFor(0, historyEndingDaysAfterMonday(4)));
  }

  @Test
  void sellDateIsCountedFromLastEntryOfHistory() {
    // Last close is Tuesday 2026-01-06
    assertEquals(LocalDate.of(2026, 1, 7), sellDateFor(1, historyEndingDaysAfterMonday(1)));
  }

  @Test
  void sellDateSkipsWeekend() {
    // Friday + 1 trading day = Monday
    assertEquals(LocalDate.of(2026, 1, 12), sellDateFor(1, historyEndingDaysAfterMonday(4)));
  }

  @Test
  void sellDateFromWeekendStartsOnMonday() {
    // Saturday + 1 trading day = Monday
    assertEquals(LocalDate.of(2026, 1, 12), sellDateFor(1, historyEndingDaysAfterMonday(5)));
  }

  @Test
  void fiveTradingDaysIsOneCalendarWeek() {
    // Monday + 5 trading days = next Monday
    assertEquals(LocalDate.of(2026, 1, 12), sellDateFor(5, historyEndingDaysAfterMonday(0)));
  }

  @Test
  void multiWeekHoldSkipsEveryWeekend() {
    // Wednesday 2026-01-07 + 10 trading days = Wednesday 2026-01-21
    assertEquals(LocalDate.of(2026, 1, 21), sellDateFor(10, historyEndingDaysAfterMonday(2)));
  }

  @Test
  void lastTradingDayUsesMarketTimeZone() {
    // Last close is 2026-01-10T02:00Z: Friday 9pm in New York, but already Saturday in UTC
    List<DailyAggregate> history =
        PriceHistories.withFactors(Instant.parse("2026-01-06T02:00:00Z"), 5, 1.01);
    strategy.result = new SellEstimate(0, 0, 100, 1, 0, true);

    assertEquals(LocalDate.of(2026, 1, 9),
        projector.project(NEW_YORK, history, 1000, 100, PROFILE).getSellDate());
    assertEquals(LocalDate.of(2026, 1, 10),
        projector.project(ZoneOffset.UTC, history, 1000, 100, PROFILE).getSellDate());
  }

  private static class StubStrategy implements SellStrategy {
    SellEstimate result = new SellEstimate(3, 0.1, 110, 10, 100, true);
    boolean called;
    double amount;
    double purchasePrice;
    double currentPrice;
    GrowthStats stats;
    RiskProfile profile;

    @Override
    public SellEstimate estimate(double amount, double purchasePrice, double currentPrice,
                                 GrowthStats stats, RiskProfile profile) {
      // Estimates a sell date/price with simple hard-coded logic so test cases can ensure
      // correctness of the sell projector itself.
      this.called = true;
      this.amount = amount;
      this.purchasePrice = purchasePrice;
      this.currentPrice = currentPrice;
      this.stats = stats;
      this.profile = profile;
      return result;
    }
  }
}
