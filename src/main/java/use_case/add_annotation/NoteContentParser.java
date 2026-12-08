package use_case.add_annotation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Splits a note into plain text and math. A note is plain text except where the user
 * marked math with the standard LaTeX delimiters: {@code \( ... \)} for math inside a
 * line and {@code \[ ... \]} for math on a line of its own.
 *
 * <p>Dollar signs are ordinary text, so "costs $5" is never read as math: math appears
 * only where the user asked for it. A doubled backslash ({@code \\}) is kept as text and
 * never starts or ends math, which is also how LaTeX line breaks inside math stay intact.
 */
public final class NoteContentParser {
  /** Character after a backslash that opens inline math. */
  private static final char INLINE_OPEN = '(';
  /** Character after a backslash that closes inline math. */
  private static final char INLINE_CLOSE = ')';
  /** Character after a backslash that opens display math. */
  private static final char DISPLAY_OPEN = '[';
  /** Character after a backslash that closes display math. */
  private static final char DISPLAY_CLOSE = ']';
  /** Length of a delimiter such as {@code \(}. */
  private static final int DELIMITER_LENGTH = 2;

  private NoteContentParser() { }

  /**
   * Splits note content into text and math segments, in order. Consecutive text is
   * merged into one segment, and empty text is left out.
   *
   * @param content the note as the user typed it
   * @return the segments; empty for empty content
   * @throws IllegalArgumentException if a math delimiter is unmatched or math is empty,
   *     with a message that tells the user what to fix
   */
  public static List<NoteSegment> parse(final String content) {
    final List<NoteSegment> segments = new ArrayList<>();
    final StringBuilder text = new StringBuilder();
    int index = 0;
    while (index < content.length()) {
      final char current = content.charAt(index);
      if (current != '\\' || index + 1 >= content.length()) {
        text.append(current);
        index++;
      } else {
        final char next = content.charAt(index + 1);
        if (next == INLINE_OPEN || next == DISPLAY_OPEN) {
          flushText(segments, text);
          index = readMath(content, index, next == DISPLAY_OPEN, segments);
        } else if (next == INLINE_CLOSE || next == DISPLAY_CLOSE) {
          throw new IllegalArgumentException(
              "\\" + next + " ends math that was never started. Remove it, or add \\"
                  + (next == INLINE_CLOSE ? INLINE_OPEN : DISPLAY_OPEN)
                  + " before the math.");
        } else {
          text.append(current).append(next);
          index += DELIMITER_LENGTH;
        }
      }
    }
    flushText(segments, text);
    return Collections.unmodifiableList(segments);
  }

  /**
   * Checks that note content is well formed without keeping the segments.
   *
   * @param content the note as the user typed it
   * @throws IllegalArgumentException if a math delimiter is unmatched or math is empty
   */
  public static void validate(final String content) {
    parse(content);
  }

  /**
   * Reads one piece of math whose opening delimiter starts at {@code start}.
   *
   * @return the index just past the closing delimiter
   */
  private static int readMath(
      final String content,
      final int start,
      final boolean display,
      final List<NoteSegment> segments) {
    final char closer = display ? DISPLAY_CLOSE : INLINE_CLOSE;
    final String opener = "\\" + (display ? DISPLAY_OPEN : INLINE_OPEN);
    final int bodyStart = start + DELIMITER_LENGTH;
    final int end = findCloser(content, bodyStart, closer);
    if (end < 0) {
      throw new IllegalArgumentException(
          "Math started with " + opener + " is never closed. Add \\" + closer + " after it.");
    }
    final String math = content.substring(bodyStart, end).trim();
    if (math.isEmpty()) {
      throw new IllegalArgumentException(
          "The math between " + opener + " and \\" + closer + " is empty. Type a formula"
              + " or remove the delimiters.");
    }
    segments.add(
        new NoteSegment(
            display ? NoteSegment.Kind.DISPLAY_MATH : NoteSegment.Kind.INLINE_MATH, math));
    return end + DELIMITER_LENGTH;
  }

  /**
   * Finds the backslash of the closing delimiter, skipping escaped pairs such as
   * {@code \\} and commands such as {@code \alpha}.
   *
   * @return the index of the backslash, or -1 if there is none
   */
  private static int findCloser(final String content, final int from, final char closer) {
    int index = from;
    while (index < content.length()) {
      if (content.charAt(index) != '\\' || index + 1 >= content.length()) {
        index++;
      } else if (content.charAt(index + 1) == closer) {
        return index;
      } else {
        index += DELIMITER_LENGTH;
      }
    }
    return -1;
  }

  private static void flushText(final List<NoteSegment> segments, final StringBuilder text) {
    if (text.length() > 0) {
      segments.add(new NoteSegment(NoteSegment.Kind.TEXT, text.toString()));
      text.setLength(0);
    }
  }
}
