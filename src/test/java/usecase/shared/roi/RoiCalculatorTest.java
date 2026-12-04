package usecase.shared.roi;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Tests for {@link RoiCalculator}.
 */
class RoiCalculatorTest {
  private static final double DELTA = 1e-6;

  @Test
  void wholeSharesGrowAtYearlyRate() {
    // $1000 buys 9 shares at $110 ($990); the price grew 10% in one year.
    final RoiEstimate estimate = RoiCalculator.estimate(1000, 100, 110, 1);

    assertEquals(9, estimate.getShares());
    assertEquals(110.0, estimate.getSharePrice(), DELTA);
    assertEquals(99.0, estimate.getProfit(), DELTA);
    assertEquals(1099.0, estimate.getEstimatedValue(), DELTA);
    assertEquals(9.9, estimate.getPercentageReturn(), DELTA);
  }

  @Test
  void multiYearHistoryUsesAverageYearlyGrowth() {
    // The price doubles over 2 years: about 41.4% per year.
    final RoiEstimate estimate = RoiCalculator.estimate(1000, 50, 100, 2);

    assertEquals(1000 * (Math.sqrt(2) - 1), estimate.getProfit(), DELTA);
  }

  @Test
  void amountBelowOneShareBuysNothing() {
    final RoiEstimate estimate = RoiCalculator.estimate(50, 100, 110, 1);

    assertEquals(0, estimate.getShares());
    assertEquals(0.0, estimate.getProfit(), DELTA);
    assertEquals(50.0, estimate.getEstimatedValue(), DELTA);
  }
}
