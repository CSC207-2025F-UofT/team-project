package use_case.highlight_text;

/** Input data naming a selected range of glyphs to highlight. */
public final class HighlightTextInputData {
  /** Identifier of the open document. */
  private final String documentId;
  /** Path of the open PDF. */
  private final String filePath;
  /** One-based page number. */
  private final int page;
  /** Index of the glyph where the selection started. */
  private final int anchorIndex;
  /** Index of the glyph where the selection ended. */
  private final int focusIndex;

  /**
   * Creates the input data. The two indexes may be given in either order.
   *
   * @param document identifier of the open document
   * @param path path of the open PDF
   * @param pageNumber one-based page number
   * @param anchor index of the glyph where the selection started
   * @param focus index of the glyph where the selection ended
   */
  public HighlightTextInputData(
      final String document,
      final String path,
      final int pageNumber,
      final int anchor,
      final int focus) {
    this.documentId = document;
    this.filePath = path;
    this.page = pageNumber;
    this.anchorIndex = anchor;
    this.focusIndex = focus;
  }

  /** Returns the identifier of the open document. */
  public String getDocumentId() {
    return documentId;
  }

  /** Returns the path of the open PDF. */
  public String getFilePath() {
    return filePath;
  }

  /** Returns the one-based page number. */
  public int getPage() {
    return page;
  }

  /** Returns the index of the glyph where the selection started. */
  public int getAnchorIndex() {
    return anchorIndex;
  }

  /** Returns the index of the glyph where the selection ended. */
  public int getFocusIndex() {
    return focusIndex;
  }
}
