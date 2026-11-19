package interfaceadapter.search;

import java.util.List;

/**
 * Everything the search screen shows. Either {@code results} is filled in, or there is a message
 * (title and body) explaining why there are none.
 *
 * @param query the last query searched, trimmed; empty before the first search
 * @param results the rows to list, best match first; empty when showing a message
 * @param summary the line above the results, e.g. "3 results for “app”"; empty if no results
 * @param messageTitle heading of the message card, or null if there are results
 * @param messageBody text of the message card, or null if there are results
 * @param retryable true if the message card should offer "Retry"
 */
public record SearchState(
    String query,
    List<Row> results,
    String summary,
    String messageTitle,
    String messageBody,
    boolean retryable) {

  /** Copies the list so the state can't change after it is built. */
  public SearchState {
    results = List.copyOf(results);
  }

  /** What the screen shows before anything has been searched. */
  public static SearchState initial() {
    return message(
        "", "Search for a stock", "Type a ticker or company name, then press Enter.", false);
  }

  /** A state with a message card and no results. */
  static SearchState message(String query, String title, String body, boolean retryable) {
    return new SearchState(query, List.of(), "", title, body, retryable);
  }

  /** True if this state shows results rather than a message. */
  public boolean hasResults() {
    return !results.isEmpty();
  }

  /**
   * One stock in the results list.
   *
   * @param ticker the ticker symbol, for example {@code "AAPL"}
   * @param name the company name
   * @param exchange the exchange it trades on
   */
  public record Row(String ticker, String name, String exchange) {}
}
