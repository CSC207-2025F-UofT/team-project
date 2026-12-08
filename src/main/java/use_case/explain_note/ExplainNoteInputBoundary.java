package use_case.explain_note;

/** Entry point for the explain-note use case. */
public interface ExplainNoteInputBoundary {
  /**
   * Explains the requested annotation.
   *
   * @param inputData the note and its location
   */
  void explain(ExplainNoteInputData inputData);

  /**
   * Switches the explanation strategy at runtime.
   *
   * @param provider the provider to use
   */
  void setProvider(ExplanationProvider provider);
}
