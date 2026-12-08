package interface_adapter.add_annotation;

import java.util.List;

/**
 * A note ready to draw: its parts in order, plus a problem to show the user when the note
 * is not well formed. The view draws text parts as text and math parts as LaTeX.
 */
public final class NoteDisplay {

  /** The parts, in order. */
  private final List<NotePart> parts;
  /** What is wrong with the note, or null when it is well formed. */
  private final String problem;

  /**
   * Creates a note display.
   *
   * @param noteParts the parts, in order
   * @param noteProblem what is wrong with the note, or null when it is well formed
   */
  public NoteDisplay(final List<NotePart> noteParts, final String noteProblem) {
    this.parts = List.copyOf(noteParts);
    this.problem = noteProblem;
  }

  /**
   * Returns the parts, in order.
   *
   * @return an unmodifiable list of parts
   */
  public List<NotePart> getParts() {
    return parts;
  }

  /**
   * Returns what is wrong with the note.
   *
   * @return the problem, or null when the note is well formed
   */
  public String getProblem() {
    return problem;
  }

  /**
   * Returns whether the note is well formed.
   *
   * @return true when there is no problem
   */
  public boolean isWellFormed() {
    return problem == null;
  }
}
