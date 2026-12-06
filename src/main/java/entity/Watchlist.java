package entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * The stocks a user follows without buying them (US-09), in the order they were added. A
 * ticker is on the list at most once, and the list holds at most {@link #MAX_SIZE} tickers.
 *
 * <p>Tickers are kept without surrounding spaces and in upper case, so {@code " aapl"} and
 * {@code "AAPL"} are the same stock.
 */
public final class Watchlist {

  /** The most tickers a watchlist can hold. */
  public static final int MAX_SIZE = 50;

  /** What {@link #add} did. */
  public enum AddResult {
    /** The ticker was added at the end of the list. */
    ADDED,
    /** The ticker was already on the list, so nothing changed. */
    ALREADY_ON,
    /** The list already holds {@link #MAX_SIZE} tickers, so nothing changed. */
    FULL
  }

  private final List<String> tickers = new ArrayList<>();

  /** Creates an empty watchlist. */
  public Watchlist() {
  }

  /**
   * Creates a watchlist holding these tickers, in this order, for example as read back from
   * storage.
   *
   * @param tickers the tickers, oldest first
   * @throws NullPointerException if {@code tickers} is null
   * @throws IllegalArgumentException if a ticker is blank or repeated, or there are more than
   *     {@link #MAX_SIZE}
   */
  public Watchlist(List<String> tickers) {
    Objects.requireNonNull(tickers, "tickers");
    for (String ticker : tickers) {
      if (add(ticker) != AddResult.ADDED) {
        throw new IllegalArgumentException("Not a valid watchlist: " + tickers);
      }
    }
  }

  /**
   * Adds a ticker at the end of the list, unless it is already on it or the list is full.
   *
   * @param ticker the stock's ticker; spaces around it and its case don't matter
   * @return what happened
   * @throws IllegalArgumentException if {@code ticker} is null or blank
   */
  public AddResult add(String ticker) {
    String normalised = normalise(ticker);
    if (normalised.isEmpty()) {
      throw new IllegalArgumentException("A ticker can't be blank");
    }
    if (tickers.contains(normalised)) {
      return AddResult.ALREADY_ON;
    }
    if (tickers.size() >= MAX_SIZE) {
      return AddResult.FULL;
    }
    tickers.add(normalised);
    return AddResult.ADDED;
  }

  /**
   * Takes a ticker off the list.
   *
   * @param ticker the stock's ticker; spaces around it and its case don't matter
   * @return {@code true} if it was on the list
   */
  public boolean remove(String ticker) {
    return tickers.remove(normalise(ticker));
  }

  /**
   * Returns whether a ticker is on the list.
   *
   * @param ticker the stock's ticker; spaces around it and its case don't matter
   * @return {@code true} if it is on the list
   */
  public boolean contains(String ticker) {
    return tickers.contains(normalise(ticker));
  }

  /**
   * Returns the tickers, oldest first.
   *
   * @return an unchangeable copy of the tickers
   */
  public List<String> tickers() {
    return List.copyOf(tickers);
  }

  /**
   * Returns a ticker as it is stored: without surrounding spaces and in upper case.
   *
   * @param ticker the ticker as entered, possibly null
   * @return the stored form, or an empty string for null
   */
  public static String normalise(String ticker) {
    // Locale.ROOT gives the same result on every computer.
    return ticker == null ? "" : ticker.strip().toUpperCase(Locale.ROOT);
  }
}
