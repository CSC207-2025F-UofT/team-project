package dataaccess;

import entity.PricePoint;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Helpers for lists of daily price points, shared by the stock data gateways. */
final class PricePoints {

  private PricePoints() {
  }

  /**
   * Picks out the price points that fall between two dates.
   *
   * @param points the price points to pick from
   * @param from the first day to include
   * @param to the last day to include
   * @return the points dated from {@code from} to {@code to}, both included, in the order they
   *     appear in {@code points}; never null, and cannot be modified
   */
  static List<PricePoint> between(List<PricePoint> points, LocalDate from, LocalDate to) {
    List<PricePoint> inRange = new ArrayList<>();
    for (PricePoint point : points) {
      if (!point.date().isBefore(from) && !point.date().isAfter(to)) {
        inRange.add(point);
      }
    }
    return List.copyOf(inRange);
  }
}
