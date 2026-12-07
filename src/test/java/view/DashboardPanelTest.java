package view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entity.PdfDocument;
import java.awt.Component;
import java.awt.Container;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JList;
import org.junit.jupiter.api.Test;

class DashboardPanelTest {
  @Test
  void previouslySelectedDocumentCanBeSelectedAgainAfterReturningToDashboard() {
    final AtomicInteger openCount = new AtomicInteger();
    final DashboardPanel panel =
        new DashboardPanel(
            Collections.singletonList(new PdfDocument("doc-1", "Lecture", "/lecture.pdf", 2)),
            () -> {},
            document -> openCount.incrementAndGet());
    final JList<?> documentList = findDocumentList(panel);

    documentList.setSelectedIndex(0);
    panel.clearSelection();
    documentList.setSelectedIndex(0);

    assertEquals(2, openCount.get());
  }

  private static JList<?> findDocumentList(final Container container) {
    for (Component component : container.getComponents()) {
      if (component instanceof JList<?>) {
        return (JList<?>) component;
      }
      if (component instanceof Container) {
        final JList<?> result = findDocumentList((Container) component);
        if (result != null) {
          return result;
        }
      }
    }
    return null;
  }
}
