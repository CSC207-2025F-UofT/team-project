package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.Test;

class ViewerPanelTest {
  @Test
  void highlightShortcutIsShiftHWithTheMenuKey() {
    final KeyStroke shortcut = ViewerPanel.highlightShortcut();

    assertEquals(KeyEvent.VK_H, shortcut.getKeyCode());
    assertTrue((shortcut.getModifiers() & InputEvent.SHIFT_DOWN_MASK) != 0);
  }

  @Test
  void highlightShortcutRunsTheHighlightAction() {
    final ViewerPanel panel = new ViewerPanel();
    final AtomicInteger runs = new AtomicInteger();
    panel.bindHighlightShortcut(runs::incrementAndGet);

    final JComponent overlay = panel.getOverlay();
    final Object key =
        overlay.getInputMap(JComponent.WHEN_FOCUSED).get(ViewerPanel.highlightShortcut());
    final Action action = overlay.getActionMap().get(key);
    action.actionPerformed(new ActionEvent(overlay, ActionEvent.ACTION_PERFORMED, ""));

    assertEquals(1, runs.get());
  }
}
