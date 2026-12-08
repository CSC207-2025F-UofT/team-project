package use_case.highlight_text;

/** Output data describing a saved highlight. */
public final class HighlightTextOutputData {
  /** Identifier of the saved highlight. */
  private final String annotationId;
  /** One-based page number. */
  private final int page;
  /** Index of the first highlighted glyph. */
  private final int startIndex;
  /** Index of the last highlighted glyph. */
  private final int endIndex;
  /** The highlighted text, as it would be copied. */
  private final String text;

  /**
   * Creates the output data.
   *
   * @param id identifier of the saved highlight
   * @param pageNumber one-based page number
   * @param start index of the first highlighted glyph
   * @param end index of the last highlighted glyph
   * @param highlightedText the highlighted text
   */
  public HighlightTextOutputData(
      final String id,
      final int pageNumber,
      final int start,
      final int end,
      final String highlightedText) {
    this.annotationId = id;
    this.page = pageNumber;
    this.startIndex = start;
    this.endIndex = end;
    this.text = highlightedText;
  }

  /** Returns the identifier of the saved highlight. */
  public String getAnnotationId() {
    return annotationId;
  }

  /** Returns the one-based page number. */
  public int getPage() {
    return page;
  }

  /** Returns the index of the first highlighted glyph. */
  public int getStartIndex() {
    return startIndex;
  }

  /** Returns the index of the last highlighted glyph. */
  public int getEndIndex() {
    return endIndex;
  }

  /** Returns the highlighted text. */
  public String getText() {
    return text;
  }
}
