package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static view.ResumeViewTestSupport.all;
import static view.ResumeViewTestSupport.fullDraft;

import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import javax.swing.JComponent;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import org.junit.jupiter.api.Test;

class ResumePreviewPanelTest {
  private final ResumePreviewPanel panel = new ResumePreviewPanel("Nothing yet.");

  @Test
  void startsWithThePlaceholder() {
    assertEquals("Nothing yet.", panel.getPreviewText());
    assertEquals(0, panel.getPageCount());
  }

  @Test
  void missingOrUnreadableBytesShowMessage() {
    panel.showPdf(null);
    assertEquals("No resume to preview.", panel.getPreviewText());

    panel.showPdf(new byte[0]);
    assertEquals("No resume to preview.", panel.getPreviewText());

    panel.showPdf("%PDF-not really".getBytes(StandardCharsets.US_ASCII));
    assertTrue(panel.getPreviewText().contains("A preview is not available"));
    assertEquals(0, panel.getPageCount());
  }

  @Test
  void drawsEachPageScaledToTheWidth() {
    panel.showPdf(SimpleResumePdfRenderer.render(fullDraft()));
    assertEquals(1, panel.getPageCount());

    panel.setSize(400, 500);
    layoutAll(panel);
    BufferedImage image = new BufferedImage(400, 500, BufferedImage.TYPE_INT_RGB);
    Graphics2D graphics = image.createGraphics();
    panel.paint(graphics);
    graphics.dispose();

    assertNotEquals(0xFF000000, image.getRGB(200, 100));
  }

  @Test
  void pagesScrollVerticallyAndFitTheWidth() {
    panel.showPdf(SimpleResumePdfRenderer.render(fullDraft()));
    Scrollable pages = all(panel, Scrollable.class).stream()
        .filter(component -> component.getClass().getSimpleName().equals("PagesPanel"))
        .findFirst().orElseThrow();
    Rectangle visible = new Rectangle(0, 0, 300, 200);

    assertTrue(pages.getPreferredScrollableViewportSize().height > 0);
    assertEquals(16, pages.getScrollableUnitIncrement(visible, SwingConstants.VERTICAL, 1));
    assertEquals(200, pages.getScrollableBlockIncrement(visible, SwingConstants.VERTICAL, 1));
    assertEquals(300, pages.getScrollableBlockIncrement(visible, SwingConstants.HORIZONTAL, 1));
    assertTrue(pages.getScrollableTracksViewportWidth());
    assertFalse(pages.getScrollableTracksViewportHeight());
  }

  private static void layoutAll(Container container) {
    container.doLayout();
    for (Component child : container.getComponents()) {
      if (child instanceof JComponent) {
        child.setSize(child.getParent().getSize());
        layoutAll((JComponent) child);
      }
    }
  }
}
