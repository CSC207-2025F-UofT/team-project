package use_case.highlight_text;

/** Input boundary for highlighting selected text. */
public interface HighlightTextInputBoundary {
  /**
   * Highlights the copyable text in a range of glyphs and saves the highlight.
   *
   * @param inputData the document, page and glyph range
   */
  void highlight(HighlightTextInputData inputData);
}
