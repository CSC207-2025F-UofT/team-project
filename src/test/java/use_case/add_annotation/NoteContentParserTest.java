package use_case.add_annotation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class NoteContentParserTest {

  private static NoteSegment text(String value) {
    return new NoteSegment(NoteSegment.Kind.TEXT, value);
  }

  private static NoteSegment inline(String value) {
    return new NoteSegment(NoteSegment.Kind.INLINE_MATH, value);
  }

  private static NoteSegment display(String value) {
    return new NoteSegment(NoteSegment.Kind.DISPLAY_MATH, value);
  }

  @Test
  void plainTextIsOneTextSegment() {
    assertEquals(List.of(text("Read section 2 again")),
        NoteContentParser.parse("Read section 2 again"));
  }

  @Test
  void emptyContentHasNoSegments() {
    assertTrue(NoteContentParser.parse("").isEmpty());
  }

  @Test
  void dollarSignsStayText() {
    assertEquals(List.of(text("Costs $5 or $x$")), NoteContentParser.parse("Costs $5 or $x$"));
  }

  @Test
  void inlineMathSplitsTheText() {
    assertEquals(
        List.of(text("Since "), inline("a^2 + b^2 = c^2"), text(", done.")),
        NoteContentParser.parse("Since \\(a^2 + b^2 = c^2\\), done."));
  }

  @Test
  void displayMathIsItsOwnSegment() {
    assertEquals(
        List.of(text("Sum:"), display("\\sum_{i=1}^n i")),
        NoteContentParser.parse("Sum:\\[ \\sum_{i=1}^n i \\]"));
  }

  @Test
  void commandsInsideMathDoNotEndIt() {
    assertEquals(
        List.of(inline("\\left( \\frac{1}{2} \\right)")),
        NoteContentParser.parse("\\(\\left( \\frac{1}{2} \\right)\\)"));
  }

  @Test
  void doubledBackslashNeitherStartsNorEndsMath() {
    assertEquals(List.of(text("a \\\\(b")), NoteContentParser.parse("a \\\\(b"));
    assertEquals(
        List.of(display("a \\\\ b")), NoteContentParser.parse("\\[a \\\\ b\\]"));
  }

  @Test
  void otherBackslashesInTextAreKept() {
    assertEquals(List.of(text("C:\\notes\\")), NoteContentParser.parse("C:\\notes\\"));
  }

  @Test
  void unclosedInlineMathIsRejected() {
    final IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> NoteContentParser.parse("\\(x"));
    assertEquals("Math started with \\( is never closed. Add \\) after it.", error.getMessage());
  }

  @Test
  void inlineMathIsNotClosedByDisplayCloser() {
    assertThrows(IllegalArgumentException.class, () -> NoteContentParser.parse("\\(x\\]"));
  }

  @Test
  void strayCloserIsRejected() {
    final IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> NoteContentParser.parse("x\\] y"));
    assertEquals(
        "\\] ends math that was never started. Remove it, or add \\[ before the math.",
        error.getMessage());
  }

  @Test
  void emptyMathIsRejected() {
    assertThrows(IllegalArgumentException.class, () -> NoteContentParser.parse("see \\( \\)"));
  }
}
