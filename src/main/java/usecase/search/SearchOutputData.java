package usecase.search;

import java.util.List;

/**
 * The stocks a search found.
 *
 * @param query the query that was searched, trimmed
 * @param results the matching stocks, best match first; never empty
 */
public record SearchOutputData(String query, List<Result> results) {

  /** Copies the list so later changes to the caller's list don't leak in. */
  public SearchOutputData {
    results = List.copyOf(results);
  }

  /**
   * One stock in the results.
   *
   * @param ticker the ticker symbol, for example {@code "AAPL"}
   * @param name the company name, for example {@code "Apple Inc."}
   * @param exchange the exchange it trades on, for example {@code "NASDAQ"}
   */
  public record Result(String ticker, String name, String exchange) {}
}
