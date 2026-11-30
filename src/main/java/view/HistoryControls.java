package view;

import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.JButton;
import javax.swing.JPanel;

/** Keeps action availability intact when login enables or disables the entire page. */
public abstract class HistoryControls extends JPanel {
  protected final JButton undo = new JButton("Undo");
  protected final JButton redo = new JButton("Redo");

  protected HistoryControls() {
    add(undo);
    add(redo);
  }

  public final void bindShortcuts(JComponent screen) {
    bind(screen, WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
  }

  protected final void bindFocusedField(JComponent field) {
    bind(field, WHEN_FOCUSED);
  }

  private void bind(JComponent component, int condition) {
    for (int modifier : new int[]{InputEvent.CTRL_DOWN_MASK, InputEvent.META_DOWN_MASK}) {
      component.getInputMap(condition).put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, modifier), "historyUndo");
      component.getInputMap(condition).put(KeyStroke.getKeyStroke(KeyEvent.VK_Z,
          modifier | InputEvent.SHIFT_DOWN_MASK), "historyRedo");
    }
    bindAction(component, "historyUndo", undo);
    bindAction(component, "historyRedo", redo);
  }

  private static void bindAction(JComponent component, String name, JButton button) {
    component.getActionMap().put(name, new AbstractAction() {
      @Override public void actionPerformed(ActionEvent event) {
        if (button.isEnabled()) { button.doClick(0); }
      }
    });
  }

  public abstract void refresh();

  @Override
  public void setEnabled(boolean enabled) {
    super.setEnabled(enabled);
    refresh();
  }
}
