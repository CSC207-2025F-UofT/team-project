package usecase.shared.projection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.GrowthStats;
import entities.RiskProfile;
import org.junit.jupiter.api.Test;
import testutil.PriceHistories;

class TargetGainSellStrategyTest {
  private static final double EPS = 1e-9;

  private final TargetGainSellStrategy strategy = new TargetGainSellStrategy();

  /** Builds growth stats from closes that start at 100 and change by the given factors in turn. */
  private static GrowthStats statsFromFactors(int days, double... factors) {
    return new GrowthStats(PriceHistories.withFactors(PriceHistories.DEFAULT_START, days, factors));
  }

  /** Growth stats with a constant daily return of the given factor (zero volatility). */
  private static GrowthStats constantGrowth(double factor) {
    return statsFromFactors(10, factor);
  }

  @Test
  void targetReachedWithinMaxHoldPeriod() {
    GrowthStats stats = constantGrowth(1.01);

    SellEstimate estimate = strategy.estimate(1000, 100, 100, stats, new RiskProfile(0.05, 100));

    // ceil(ln(1.05) / ln(1.01)) = ceil(4.90) = 5
    assertEquals(5, estimate.getHoldPeriod());
    assertTrue(estimate.isTargetReached());
    assertEquals(10, estimate.getShares());
    double expectedPrice = 100 * Math.exp(stats.getAverageDailyReturn() * 5);
    assertEquals(expectedPrice, estimate.getSellPrice(), EPS);
    assertTrue(estimate.getSellPrice() >= 105);
    assertEquals(10 * (expectedPrice - 100), estimate.getReturns(), EPS);
  }

  @Test
  void targetReachedExactlyAtMaxHoldPeriod() {
    SellEstimate estimate = strategy.estimate(1000, 100, 100, constantGrowth(1.01),
            new RiskProfile(0.05, 5));

    assertEquals(5, estimate.getHoldPeriod());
    assertTrue(estimate.isTargetReached());
  }

  @Test
  void targetNotReachableWithinMaxHoldPeriodHoldsForMax() {
    GrowthStats stats = constantGrowth(1.01);

    SellEstimate estimate = strategy.estimate(1000, 100, 100, stats, new RiskProfile(0.05, 4));

    assertEquals(4, estimate.getHoldPeriod());
    assertFalse(estimate.isTargetReached());
    double expectedPrice = 100 * Math.exp(stats.getAverageDailyReturn() * 4);
    assertEquals(expectedPrice, estimate.getSellPrice(), EPS);
    assertTrue(estimate.getSellPrice() < 105);
  }

  @Test
  void decliningStockHoldsForMaxWithoutReachingTarget() {
    GrowthStats stats = constantGrowth(0.99);

    SellEstimate estimate = strategy.estimate(1000, 100, 100, stats, new RiskProfile(0.05, 20));

    assertEquals(20, estimate.getHoldPeriod());
    assertFalse(estimate.isTargetReached());
    assertTrue(estimate.getSellPrice() < 100);
    assertTrue(estimate.getReturns() < 0);
  }

  @Test
  void flatStockHoldsForMaxAtCurrentPrice() {
    SellEstimate estimate = strategy.estimate(1000, 100, 100, constantGrowth(1.0),
            new RiskProfile(0.05, 20));

    assertEquals(20, estimate.getHoldPeriod());
    assertFalse(estimate.isTargetReached());
    assertEquals(100, estimate.getSellPrice(), EPS);
    assertEquals(0, estimate.getReturns(), EPS);
  }

  @Test
  void currentPriceAboveTargetSellsImmediately() {
    SellEstimate estimate = strategy.estimate(1000, 100, 110, constantGrowth(1.01),
            new RiskProfile(0.05, 100));

    assertEquals(0, estimate.getHoldPeriod());
    assertTrue(estimate.isTargetReached());
    assertEquals(110, estimate.getSellPrice(), EPS);
    assertEquals(0, estimate.getError(), EPS);
    assertEquals(10 * (110 - 100), estimate.getReturns(), EPS);
  }

  @Test
  void currentPriceExactlyAtTargetSellsImmediately() {
    SellEstimate estimate = strategy.estimate(1000, 100, 100 * 1.25, constantGrowth(0.99),
            new RiskProfile(0.25, 100));

    assertEquals(0, estimate.getHoldPeriod());
    assertTrue(estimate.isTargetReached());
  }

  @Test
  void targetIsMeasuredFromPurchasePriceNotCurrentPrice() {
    GrowthStats stats = constantGrowth(1.01);

    // Bought at 100, now at 103: only about 1.9% more is needed to reach the 5% target
    SellEstimate estimate = strategy.estimate(1000, 100, 103, stats, new RiskProfile(0.05, 100));

    int expectedDays = (int) Math.ceil(Math.log(105.0 / 103) / stats.getAverageDailyReturn());
    assertEquals(2, expectedDays);
    assertEquals(expectedDays, estimate.getHoldPeriod());
    assertTrue(estimate.isTargetReached());
    assertEquals(103 * Math.exp(stats.getAverageDailyReturn() * 2), estimate.getSellPrice(), EPS);
  }

  @Test
  void priceDropLengthensHoldPeriod() {
    GrowthStats stats = constantGrowth(1.01);
    RiskProfile profile = new RiskProfile(0.05, 100);

    SellEstimate unchanged = strategy.estimate(1000, 100, 100, stats, profile);
    SellEstimate dropped = strategy.estimate(1000, 100, 95, stats, profile);

    assertTrue(dropped.getHoldPeriod() > unchanged.getHoldPeriod());
    assertEquals(unchanged.getShares(), dropped.getShares());
  }

  @Test
  void onlyWholeSharesAreBoughtAtPurchasePrice() {
    SellEstimate estimate = strategy.estimate(299.99, 100, 120, constantGrowth(1.01),
            new RiskProfile(0.05, 100));

    assertEquals(2, estimate.getShares());
    assertEquals(2 * (120 - 100), estimate.getReturns(), EPS);
  }

  @Test
  void errorIsVolatilityTimesSquareRootOfHoldPeriod() {
    // Alternating up/down days give positive average growth with non-zero volatility
    GrowthStats stats = statsFromFactors(21, 1.03, 0.98);
    assertTrue(stats.getAverageDailyReturn() > 0);
    assertTrue(stats.getVolatility() > 0);

    SellEstimate estimate = strategy.estimate(1000, 100, 100, stats, new RiskProfile(0.05, 500));

    assertTrue(estimate.isTargetReached());
    assertEquals(stats.getVolatility() * Math.sqrt(estimate.getHoldPeriod()),
            estimate.getError(), EPS);
  }

  @Test
  void zeroVolatilityGivesZeroError() {
    SellEstimate estimate = strategy.estimate(1000, 100, 100, constantGrowth(1.01),
            new RiskProfile(0.05, 100));

    assertEquals(0, estimate.getError(), 1e-6);
  }
}
