package interface_adapter.add_annotation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class NoteDisplayFormatterTest {

  @Test
  void wellFormedNoteBecomesTextAndMathParts() {
    final NoteDisplay display = NoteDisplayFormatter.format("Let \\(x > 0\\).\\[x^2\\]");

    assertTrue(display.isWellFormed());
    assertNull(display.getProblem());
    assertEquals(
        List.of(
            new NoteDisplay.Part(NoteDisplay.PartKind.TEXT, "Let "),
            new NoteDisplay.Part(NoteDisplay.PartKind.INLINE_MATH, "x > 0"),
            new NoteDisplay.Part(NoteDisplay.PartKind.TEXT, "."),
            new NoteDisplay.Part(NoteDisplay.PartKind.DISPLAY_MATH, "x^2")),
        display.getParts());
  }

  @Test
  void malformedNoteIsShownAsTextWithTheProblem() {
    final NoteDisplay display = NoteDisplayFormatter.format("Let \\(x");

    assertFalse(display.isWellFormed());
    assertEquals("Math started with \\( is never closed. Add \\) after it.",
        display.getProblem());
    assertEquals(
        List.of(new NoteDisplay.Part(NoteDisplay.PartKind.TEXT, "Let \\(x")),
        display.getParts());
  }

  @Test
  void nullContentIsAnEmptyNote() {
    final NoteDisplay display = NoteDisplayFormatter.format(null);

    assertTrue(display.isWellFormed());
    assertTrue(display.getParts().isEmpty());
  }
}
