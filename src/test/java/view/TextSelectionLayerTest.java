package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.select_text.TextLayerViewModelState.TextBox;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class TextSelectionLayerTest {
  private static final int SIZE = 100;
  /** "ab" then a line break then "c": the boxes sit at x 10, 20 and 60 pixels. */
  private static final List<TextBox> BOXES =
      Arrays.asList(
          new TextBox(0.10, 0.10, 0.08, 0.08, true, false),
          new TextBox(0.20, 0.10, 0.08, 0.08, true, false),
          new TextBox(0, 0, 0, 0, false, true),
          new TextBox(0.60, 0.50, 0.08, 0.08, true, false));

  private final TextSelectionLayer layer = new TextSelectionLayer();

  TextSelectionLayerTest() {
    layer.setSize(SIZE, SIZE);
    layer.setBoxes(BOXES);
  }

  @Test
  void paintsSavedHighlightOnlyOnItsPage() {
    layer.addHighlight("h-1", 2, 0, 1);

    layer.setPage(1);
    assertFalse(isPainted(paint(), 14, 14));

    layer.setPage(2);
    final BufferedImage image = paint();
    assertTrue(isPainted(image, 14, 14));
    assertTrue(isPainted(image, 24, 14));
    assertFalse(isPainted(image, 64, 54));
  }

  @Test
  void keepsHighlightsWhenThePageTextIsReloaded() {
    layer.addHighlight("h-1", 1, 3, 3);
    layer.clear();
    layer.setBoxes(BOXES);

    assertTrue(isPainted(paint(), 64, 54));
  }

  @Test
  void ignoresGlyphIndexesBeyondThePage() {
    layer.addHighlight("h-1", 1, 3, 50);

    assertTrue(isPainted(paint(), 64, 54));
  }

  @Test
  void removesAndClearsHighlights() {
    layer.addHighlight("h-1", 1, 0, 0);
    layer.addHighlight("h-2", 1, 3, 3);
    layer.addHighlight("h-3", 4, 0, 1);

    assertTrue(layer.removeHighlight("h-1"));
    assertFalse(layer.removeHighlight("missing"));
    assertEquals(1, layer.highlightCount(1));
    assertFalse(isPainted(paint(), 14, 14));

    layer.clearHighlights();
    assertEquals(0, layer.highlightCount(1));
    assertEquals(0, layer.highlightCount(4));
  }

  private BufferedImage paint() {
    final BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
    final Graphics2D graphics = image.createGraphics();
    try {
      layer.paint(graphics);
    } finally {
      graphics.dispose();
    }
    return image;
  }

  private static boolean isPainted(final BufferedImage image, final int x, final int y) {
    return (image.getRGB(x, y) >>> 24) != 0;
  }
}
