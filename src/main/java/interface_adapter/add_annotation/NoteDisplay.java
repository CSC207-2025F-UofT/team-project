package interface_adapter.add_annotation;

import java.util.List;
import java.util.Objects;

/**
 * A note ready to draw: its parts in order, plus a problem to show the user when the note
 * is not well formed. The view draws text parts as text and math parts as LaTeX.
 */
public final class NoteDisplay {

  /** How a part is drawn. */
  public enum PartKind {
    /** Plain text. */
    TEXT,
    /** LaTeX drawn inside the line of text. */
    INLINE_MATH,
    /** LaTeX drawn centred on its own line. */
    DISPLAY_MATH
  }

  /** One part of a note. */
  public static final class Part {
    /** How the part is drawn. */
    private final PartKind kind;
    /** The text, or the LaTeX source. */
    private final String text;

    /**
     * Creates a part.
     *
     * @param partKind how the part is drawn
     * @param partText the text, or the LaTeX source
     */
    public Part(final PartKind partKind, final String partText) {
      this.kind = Objects.requireNonNull(partKind, "kind");
      this.text = Objects.requireNonNull(partText, "text");
    }

    /**
     * Returns how the part is drawn.
     *
     * @return the part kind
     */
    public PartKind getKind() {
      return kind;
    }

    /**
     * Returns the text, or the LaTeX source.
     *
     * @return the part text
     */
    public String getText() {
      return text;
    }

    @Override
    public boolean equals(final Object other) {
      if (!(other instanceof Part)) {
        return false;
      }
      final Part that = (Part) other;
      return kind == that.kind && text.equals(that.text);
    }

    @Override
    public int hashCode() {
      return Objects.hash(kind, text);
    }
  }

  /** The parts, in order. */
  private final List<Part> parts;
  /** What is wrong with the note, or null when it is well formed. */
  private final String problem;

  /**
   * Creates a note display.
   *
   * @param noteParts the parts, in order
   * @param noteProblem what is wrong with the note, or null when it is well formed
   */
  public NoteDisplay(final List<Part> noteParts, final String noteProblem) {
    this.parts = List.copyOf(noteParts);
    this.problem = noteProblem;
  }

  /**
   * Returns the parts, in order.
   *
   * @return an unmodifiable list of parts
   */
  public List<Part> getParts() {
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
