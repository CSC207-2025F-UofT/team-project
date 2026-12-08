package use_case.explain_note;

/** Output data holding the explanation of one annotation. */
public final class ExplainNoteOutputData {
  /** The annotation that was explained. */
  private final String noteText;
  /** The explanation returned by the selected strategy. */
  private final String explanation;
  /** Which provider produced the explanation. */
  private final ExplanationProvider provider;

  /**
   * Creates output data.
   *
   * @param note the annotation text
   * @param explainedText the explanation
   * @param explanationProvider the provider that produced it
   */
  public ExplainNoteOutputData(
      final String note,
      final String explainedText,
      final ExplanationProvider explanationProvider) {
    this.noteText = note;
    this.explanation = explainedText;
    this.provider = explanationProvider;
  }

  /** @return the annotation text */
  public String getNoteText() {
    return noteText;
  }

  /** @return the explanation */
  public String getExplanation() {
    return explanation;
  }

  /** @return the provider that produced the explanation */
  public ExplanationProvider getProvider() {
    return provider;
  }
}
