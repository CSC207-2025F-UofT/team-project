package use_case.add_annotation;

import java.util.Objects;

/** One run of a note's content: either plain text or a piece of math written in LaTeX. */
public final class NoteSegment {

  /** What a segment holds. */
  public enum Kind {
    /** Plain text, shown exactly as typed. */
    TEXT,
    /** Math that flows inside a line of text, written between \( and \). */
    INLINE_MATH,
    /** Math shown on a line of its own, written between \[ and \]. */
    DISPLAY_MATH
  }

  /** What this segment holds. */
  private final Kind kind;
  /** The text, or the LaTeX source without its delimiters. */
  private final String text;

  /**
   * Creates a segment.
   *
   * @param segmentKind what the segment holds
   * @param segmentText the text, or the LaTeX source without its delimiters
   */
  public NoteSegment(final Kind segmentKind, final String segmentText) {
    this.kind = Objects.requireNonNull(segmentKind, "kind");
    this.text = Objects.requireNonNull(segmentText, "text");
  }

  /**
   * Returns what this segment holds.
   *
   * @return the segment kind
   */
  public Kind getKind() {
    return kind;
  }

  /**
   * Returns the text, or the LaTeX source without its delimiters.
   *
   * @return the segment text
   */
  public String getText() {
    return text;
  }

  /**
   * Returns whether this segment is math rather than plain text.
   *
   * @return true for inline or display math
   */
  public boolean isMath() {
    return kind != Kind.TEXT;
  }

  @Override
  public boolean equals(final Object other) {
    if (!(other instanceof NoteSegment)) {
      return false;
    }
    final NoteSegment that = (NoteSegment) other;
    return kind == that.kind && text.equals(that.text);
  }

  @Override
  public int hashCode() {
    return Objects.hash(kind, text);
  }

  @Override
  public String toString() {
    return kind + "(" + text + ")";
  }
}
