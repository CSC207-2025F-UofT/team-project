package view;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

/**
 * Lets the arrow keys move between toggle buttons that work as one choice, like radio buttons:
 * Buy or Sell, or a chart range.
 *
 * <p>Swing puts only the first button of a {@link javax.swing.ButtonGroup} in the Tab order,
 * and unlike radio buttons, toggle buttons get no arrow keys. Without this, the other buttons
 * can't be reached from the keyboard at all.
 */
final class ArrowKeyGroup {

  private static final String PREVIOUS = "previousInGroup";
  private static final String NEXT = "nextInGroup";

  private ArrowKeyGroup() {}

  /**
   * Makes Left and Up pick the previous button, and Right and Down the next one, wrapping at
   * the ends and skipping buttons that are off. Picking a button focuses and clicks it.
   *
   * @param buttons the buttons, in the order they are shown
   */
  static void link(List<? extends AbstractButton> buttons) {
    for (int i = 0; i < buttons.size(); i++) {
      AbstractButton button = buttons.get(i);
      int index = i;
      bind(button, PREVIOUS, () -> pick(buttons, index, -1), KeyEvent.VK_LEFT, KeyEvent.VK_UP);
      bind(button, NEXT, () -> pick(buttons, index, 1), KeyEvent.VK_RIGHT, KeyEvent.VK_DOWN);
    }
  }

  private static void bind(AbstractButton button, String name, Runnable action, int... keys) {
    for (int key : keys) {
      button.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(key, 0), name);
    }
    button.getActionMap().put(name, new AbstractAction() {
      @Override
      public void actionPerformed(ActionEvent e) {
        action.run();
      }
    });
  }

  /** Focuses and clicks the nearest button that is on, going {@code step} at a time. */
  private static void pick(List<? extends AbstractButton> buttons, int from, int step) {
    int size = buttons.size();
    for (int moved = 1; moved < size; moved++) {
      AbstractButton candidate = buttons.get(Math.floorMod(from + step * moved, size));
      if (candidate.isEnabled()) {
        candidate.requestFocusInWindow();
        candidate.doClick();
        return;
      }
    }
  }
}
