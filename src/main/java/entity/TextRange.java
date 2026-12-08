package entity;

/**
 * An inclusive range of glyph indexes on one page, in reading order.
 *
 * <p>Indexes refer to the list of {@link TextGlyph}s that text extraction returns for
 * the page, so a range keeps marking the same characters at every zoom level.
 */
public final class TextRange {
  /** Index of the first glyph in the range. */
  private final int start;
  /** Index of the last glyph in the range. */
  private final int end;

  /**
   * Creates a range.
   *
   * @param startIndex index of the first glyph, at least zero
   * @param endIndex index of the last glyph, at least {@code startIndex}
   */
  public TextRange(final int startIndex, final int endIndex) {
    if (startIndex < 0) {
      throw new IllegalArgumentException("start must not be negative");
    }
    if (endIndex < startIndex) {
      throw new IllegalArgumentException("end must not be before start");
    }
    this.start = startIndex;
    this.end = endIndex;
  }

  /** Returns the index of the first glyph in the range. */
  public int getStart() {
    return start;
  }

  /** Returns the index of the last glyph in the range. */
  public int getEnd() {
    return end;
  }

  /**
   * Returns whether every glyph of another range is also in this range.
   *
   * @param other the other range
   * @return true if this range starts at or before and ends at or after the other
   */
  public boolean contains(final TextRange other) {
    return start <= other.start && end >= other.end;
  }

  @Override
  public boolean equals(final Object other) {
    if (!(other instanceof TextRange)) {
      return false;
    }
    final TextRange that = (TextRange) other;
    return start == that.start && end == that.end;
  }

  @Override
  public int hashCode() {
    return 31 * start + end;
  }
}
