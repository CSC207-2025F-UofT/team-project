package interface_adapter.highlight_text;

import use_case.highlight_text.HighlightTextInputBoundary;
import use_case.highlight_text.HighlightTextInputData;

/** Turns highlight requests from the view into use case calls. */
public final class HighlightTextController {
  /** Use case input boundary. */
  private final HighlightTextInputBoundary inputBoundary;

  /**
   * Creates the controller.
   *
   * @param boundary the highlight text use case
   */
  public HighlightTextController(final HighlightTextInputBoundary boundary) {
    this.inputBoundary = boundary;
  }

  /**
   * Highlights the text between two glyph indexes, inclusive.
   *
   * @param documentId identifier of the open document
   * @param filePath path of the open PDF
   * @param page one-based page number
   * @param anchorIndex index where the selection started
   * @param focusIndex index where the selection ended
   */
  public void highlight(
      final String documentId,
      final String filePath,
      final int page,
      final int anchorIndex,
      final int focusIndex) {
    inputBoundary.highlight(
        new HighlightTextInputData(documentId, filePath, page, anchorIndex, focusIndex));
  }
}
