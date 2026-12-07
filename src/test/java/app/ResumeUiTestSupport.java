package app;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;

/** Finds Swing components by type, name or label so resume tests can drive the real screens. */
final class ResumeUiTestSupport {

  private ResumeUiTestSupport() {
  }

  static <T extends Component> List<T> all(Container root, Class<T> type) {
    List<T> found = new ArrayList<>();
    for (Component child : root.getComponents()) {
      if (type.isInstance(child)) {
        found.add(type.cast(child));
      }
      if (child instanceof Container) {
        found.addAll(all((Container) child, type));
      }
    }
    return found;
  }

  static Component visibleCard(Container cards) {
    for (Component card : cards.getComponents()) {
      if (card.isVisible()) {
        return card;
      }
    }
    throw new AssertionError("No visible screen");
  }

  static AbstractButton button(Container root, String text) {
    for (AbstractButton button : all(root, AbstractButton.class)) {
      if (text.equals(button.getText())) {
        return button;
      }
    }
    throw new AssertionError("No button " + text);
  }

  static JTextComponent field(Container root, String name) {
    for (JTextComponent field : all(root, JTextComponent.class)) {
      if (name.equals(field.getName())) {
        return field;
      }
    }
    throw new AssertionError("No field named " + name);
  }

  static List<JTextComponent> fields(Container root, String name) {
    List<JTextComponent> matches = new ArrayList<>();
    for (JTextComponent field : all(root, JTextComponent.class)) {
      if (name.equals(field.getName())) {
        matches.add(field);
      }
    }
    return matches;
  }

  static String labelText(Container root) {
    StringBuilder text = new StringBuilder();
    for (JLabel label : all(root, JLabel.class)) {
      text.append(label.getText()).append('\n');
    }
    return text.toString();
  }

  static <T> T onEdt(Callable<T> work) throws Exception {
    FutureTask<T> task = new FutureTask<>(work);
    SwingUtilities.invokeAndWait(task);
    return task.get();
  }
}
