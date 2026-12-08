package use_case.highlight_text;

/** Output boundary for the highlight text use case. */
public interface HighlightTextOutputBoundary {
  /**
   * Presents a saved highlight.
   *
   * @param outputData the saved highlight
   */
  void prepareSuccessView(HighlightTextOutputData outputData);

  /**
   * Presents a failure.
   *
   * @param error a message describing the failure
   */
  void prepareFailView(String error);
}
