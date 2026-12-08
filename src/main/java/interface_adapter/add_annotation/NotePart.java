package interface_adapter.add_annotation;

import java.util.Objects;

/** One part of a note ready to draw: plain text, or LaTeX shown inline or on its own line. */
public final class NotePart {

  /** How a part is drawn. */
  public enum Kind {
    /** Plain text. */
    TEXT,
    /** LaTeX drawn inside the line of text. */
    INLINE_MATH,
    /** LaTeX drawn centred on its own line. */
    DISPLAY_MATH
  }

  /** How the part is drawn. */
  private final Kind kind;
  /** The text, or the LaTeX source. */
  private final String text;

  /**
   * Creates a part.
   *
   * @param partKind how the part is drawn
   * @param partText the text, or the LaTeX source
   */
  public NotePart(final Kind partKind, final String partText) {
    this.kind = Objects.requireNonNull(partKind, "kind");
    this.text = Objects.requireNonNull(partText, "text");
  }

  /**
   * Returns how the part is drawn.
   *
   * @return the part kind
   */
  public Kind getKind() {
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
    if (!(other instanceof NotePart)) {
      return false;
    }
    final NotePart that = (NotePart) other;
    return kind == that.kind && text.equals(that.text);
  }

  @Override
  public int hashCode() {
    return Objects.hash(kind, text);
  }
}
