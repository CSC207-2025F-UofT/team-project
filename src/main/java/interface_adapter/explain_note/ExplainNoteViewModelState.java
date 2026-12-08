package interface_adapter.explain_note;

import use_case.explain_note.ExplanationProvider;

/** Immutable snapshot of an explanation result, for the view. */
public final class ExplainNoteViewModelState {
  /** The annotation that was explained. */
  private final String noteText;
  /** The explanation text. */
  private final String explanation;
  /** The provider that produced it. */
  private final ExplanationProvider provider;

  /**
   * Creates a state.
   *
   * @param note the annotation text
   * @param explanationText the explanation
   * @param explanationProvider the provider used
   */
  public ExplainNoteViewModelState(
      final String note,
      final String explanationText,
      final ExplanationProvider explanationProvider) {
    this.noteText = note;
    this.explanation = explanationText;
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

  /** @return the provider used */
  public ExplanationProvider getProvider() {
    return provider;
  }
}
