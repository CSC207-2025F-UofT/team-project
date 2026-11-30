package usecase.comparetwostocks;

import java.time.LocalDate;

/**
 * The output data for the Compare Two Stocks use case.
 */
public class CompareTwoStocksOutputData {
  private final StockComparison current;
  private final StockComparison other;
  private final double amount;
  private final LocalDate startDate;
  private final LocalDate endDate;
  private final int requestedHistoryLength;
  private final boolean historyShortened;

  /**
   * Creates the output data for a successful comparison.
   *
   * @param current The stock currently being viewed
   * @param other The stock it is compared with
   * @param amount The dollar amount invested in each stock
   * @param startDate The first trading day of the history the comparison is based on
   * @param endDate The last trading day of the history the comparison is based on
   * @param requestedHistoryLength How many years of history the user asked for
   * @param historyShortened Whether a shorter history than requested was used, because one of
   *     the stocks does not have enough history
   */
  public CompareTwoStocksOutputData(StockComparison current, StockComparison other,
                                    double amount, LocalDate startDate, LocalDate endDate,
                                    int requestedHistoryLength, boolean historyShortened) {
    this.current = current;
    this.other = other;
    this.amount = amount;
    this.startDate = startDate;
    this.endDate = endDate;
    this.requestedHistoryLength = requestedHistoryLength;
    this.historyShortened = historyShortened;
  }

  public StockComparison getCurrent() {
    return current;
  }

  public StockComparison getOther() {
    return other;
  }

  public double getAmount() {
    return amount;
  }

  public LocalDate getStartDate() {
    return startDate;
  }

  public LocalDate getEndDate() {
    return endDate;
  }

  public int getRequestedHistoryLength() {
    return requestedHistoryLength;
  }

  public boolean isHistoryShortened() {
    return historyShortened;
  }
}
