package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TextRangeTest {
  @Test
  void keepsInclusiveBounds() {
    final TextRange range = new TextRange(3, 7);

    assertEquals(3, range.getStart());
    assertEquals(7, range.getEnd());
  }

  @Test
  void allowsSingleGlyph() {
    assertEquals(4, new TextRange(4, 4).getEnd());
  }

  @Test
  void rejectsNegativeStartAndReversedBounds() {
    assertThrows(IllegalArgumentException.class, () -> new TextRange(-1, 2));
    assertThrows(IllegalArgumentException.class, () -> new TextRange(5, 4));
  }

  @Test
  void rangesWithSameBoundsAreEqual() {
    assertEquals(new TextRange(1, 2), new TextRange(1, 2));
    assertEquals(new TextRange(1, 2).hashCode(), new TextRange(1, 2).hashCode());
    assertNotEquals(new TextRange(1, 2), new TextRange(1, 3));
  }
}
