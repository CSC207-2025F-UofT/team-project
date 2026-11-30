package view;

import java.awt.Component;
import java.awt.KeyboardFocusManager;
import java.awt.KeyEventDispatcher;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;

/** Routes a visible screen's shortcuts to the same buttons used by the mouse. */
public abstract class HistoryControls extends JPanel {
  private static final Object HISTORY_OWNER = new Object();
  protected final JButton undo = new JButton("Undo");
  protected final JButton redo = new JButton("Redo");
  private JComponent screen;
  private final KeyEventDispatcher dispatcher = this::dispatchShortcut;

  protected HistoryControls() {
    bindFocusedField(this);
    add(undo);
    add(redo);
  }

  public final void bindShortcuts(JComponent page) {
    screen = page;
    bindFocusedField(page);
  }

  protected final void bindFocusedField(JComponent component) {
    component.putClientProperty(HISTORY_OWNER, this);
  }

  @Override public void addNotify() {
    super.addNotify();
    KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(dispatcher);
  }

  @Override public void removeNotify() {
    KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(dispatcher);
    super.removeNotify();
  }

  private boolean dispatchShortcut(KeyEvent event) {
    Component source = event.getComponent();
    java.awt.Window window = source instanceof java.awt.Window
        ? (java.awt.Window) source : SwingUtilities.getWindowAncestor(source);
    if (screen == null || !isShowing() || event.isConsumed()
        || window != SwingUtilities.getWindowAncestor(this)) {
      return false;
    }
    return handleShortcut(event);
  }

  /** Resolve the closest history first, e.g. name typing within the study-set list. */
  final boolean handleShortcut(KeyEvent event) {
    if (event.getID() != KeyEvent.KEY_PRESSED || event.getKeyCode() != KeyEvent.VK_Z) { return false; }
    int modifiers = event.getModifiersEx();
    boolean redoRequested = (modifiers & InputEvent.SHIFT_DOWN_MASK) != 0;
    int modifier = modifiers & ~InputEvent.SHIFT_DOWN_MASK;
    if (modifier != InputEvent.CTRL_DOWN_MASK && modifier != InputEvent.META_DOWN_MASK) { return false; }

    Component target = event.getComponent();
    HistoryControls owner = this;
    for (Component current = target; current != null; current = current.getParent()) {
      if (current instanceof JComponent) {
        Object scope = ((JComponent) current).getClientProperty(HISTORY_OWNER);
        if (scope instanceof HistoryControls) {
          // A queued key press may still name the editor that CardLayout just hid.
          if (screen == null || current == screen || SwingUtilities.isDescendingFrom(current, screen)) {
            owner = (HistoryControls) scope;
          }
          break;
        }
      }
      // Leave unrelated editable fields, including login, to their own key handling.
      if (current instanceof JTextComponent && ((JTextComponent) current).isEditable()) { return false; }
    }
    JButton button = redoRequested ? owner.redo : owner.undo;
    if (button.isEnabled()) { button.doClick(0); }
    event.consume();
    return true;
  }

  public abstract void refresh();

  @Override
  public void setEnabled(boolean enabled) {
    super.setEnabled(enabled);
    refresh();
  }
}
