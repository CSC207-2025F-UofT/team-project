package interface_adapter.explain_note;

import use_case.explain_note.ExplainNoteInputBoundary;
import use_case.explain_note.ExplainNoteInputData;
import use_case.explain_note.ExplanationProvider;

/** Turns explain requests and provider switches from the view into use-case calls. */
public final class ExplainNoteController {
  /** Use case input boundary. */
  private final ExplainNoteInputBoundary inputBoundary;

  /**
   * Creates the controller.
   *
   * @param boundary the explain-note use case
   */
  public ExplainNoteController(final ExplainNoteInputBoundary boundary) {
    this.inputBoundary = boundary;
  }

  /**
   * Explains one annotation.
   *
   * @param noteText the annotation text
   * @param filePath the open PDF path, or null when there is no document
   * @param page the one-based page the annotation is on
   */
  public void explain(final String noteText, final String filePath, final int page) {
    inputBoundary.explain(new ExplainNoteInputData(noteText, filePath, page));
  }

  /**
   * Switches the explanation strategy at runtime.
   *
   * @param provider the provider to use
   */
  public void setProvider(final ExplanationProvider provider) {
    inputBoundary.setProvider(provider);
  }
}
