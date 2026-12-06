package view;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.awt.event.ActionEvent;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

/**
 * Presses a key on a component through its key bindings, the way Swing does when the key is
 * typed. Tests run without a window, so real key events can't be sent.
 */
final class Keys {

  private Keys() {}

  /**
   * Runs what a key is bound to on a component.
   *
   * @param component the component
   * @param condition when the binding applies, such as {@link JComponent#WHEN_FOCUSED}
   * @param key the key
   * @throws AssertionError if nothing is bound to the key
   */
  static void press(JComponent component, int condition, KeyStroke key) {
    Object name = component.getInputMap(condition).get(key);
    assertNotNull(name, "nothing is bound to " + key);
    Action action = component.getActionMap().get(name);
    assertNotNull(action, "no action named " + name);
    action.actionPerformed(new ActionEvent(component, ActionEvent.ACTION_PERFORMED, ""));
  }
}
