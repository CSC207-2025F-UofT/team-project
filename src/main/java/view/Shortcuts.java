package view;

import java.awt.HeadlessException;
import java.awt.Toolkit;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.KeyStroke;

/**
 * The app's keyboard shortcuts: the menu key (Ctrl, or Cmd on a Mac) plus a key, the same
 * modifier the system's own shortcuts use.
 */
final class Shortcuts {

  private Shortcuts() {}

  /**
   * Returns the shortcut for a key.
   *
   * @param keyCode the key, such as {@link KeyEvent#VK_1}
   * @return the menu key plus that key
   */
  static KeyStroke of(int keyCode) {
    return KeyStroke.getKeyStroke(keyCode, menuKey());
  }

  /**
   * Writes a shortcut the way the system shows it, for tooltips: "Ctrl+1", or "⌘1" on a Mac.
   *
   * @param shortcut the shortcut
   * @return its text
   */
  static String describe(KeyStroke shortcut) {
    String modifiers = InputEvent.getModifiersExText(shortcut.getModifiers());
    String key = KeyEvent.getKeyText(shortcut.getKeyCode());
    // macOS writes modifier symbols with no "+" between them
    return modifiers.isEmpty() ? key
        : modifiers.endsWith("⌘") || modifiers.length() == 1 ? modifiers + key
        : modifiers + "+" + key;
  }

  /** Ctrl, or Cmd on a Mac. Ctrl when there is no screen, as in tests on a build server. */
  private static int menuKey() {
    try {
      return Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
    } catch (HeadlessException e) {
      return InputEvent.CTRL_DOWN_MASK;
    }
  }
}
