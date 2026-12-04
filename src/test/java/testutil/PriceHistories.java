package testutil;

import entities.DailyAggregate;
import java.time.Instant;
import java.util.ArrayList;

/**
 * Builds synthetic daily price histories for tests.
 */
public final class PriceHistories {
  /** Monday 2026-01-05 at 4pm New York time (market close). */
  public static final Instant DEFAULT_START = Instant.parse("2026-01-05T21:00:00Z");

  private static final long SECONDS_PER_DAY = 86400L;

  private PriceHistories() {
  }

  /**
   * Builds a history of closes starting at 100 and growing by 1% each day, one entry per
   * calendar day from {@link #DEFAULT_START}.
   *
   * @param days Number of entries
   * @return The history
   */
  public static ArrayList<DailyAggregate> growing(int days) {
    return withFactors(DEFAULT_START, days, 1.01);
  }

  /**
   * Builds a history of closes starting at 100, one entry per calendar day. Each day's close is
   * the previous close multiplied by the next factor, cycling through the factors in order.
   *
   * @param start Time of the first entry
   * @param days Number of entries
   * @param factors Daily price change factors (e.g., 1.01 for +1%)
   * @return The history
   */
  public static ArrayList<DailyAggregate> withFactors(Instant start, int days,
                                                      double... factors) {
    ArrayList<DailyAggregate> history = new ArrayList<>();
    double price = 100;
    for (int i = 0; i < days; i++) {
      history.add(new DailyAggregate(price, price, price, price, 1000, price,
              start.plusSeconds(SECONDS_PER_DAY * i)));
      price *= factors[i % factors.length];
    }
    return history;
  }
}
