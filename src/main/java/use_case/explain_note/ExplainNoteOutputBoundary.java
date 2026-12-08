package use_case.explain_note;

/** Sink for the results of the explain-note use case. */
public interface ExplainNoteOutputBoundary {
  /**
   * Presents a successful explanation.
   *
   * @param outputData the explanation
   */
  void prepareExplanationView(ExplainNoteOutputData outputData);

  /**
   * Presents a failure.
   *
   * @param error the error message
   */
  void prepareFailView(String error);
}
