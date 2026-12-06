package view;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.event.KeyEvent;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.Test;

/** Tests for {@link ArrowKeyGroup}. */
class ArrowKeyGroupTest {

  private final JToggleButton first = new JToggleButton("1M");
  private final JToggleButton second = new JToggleButton("6M");
  private final JToggleButton third = new JToggleButton("1Y");

  ArrowKeyGroupTest() {
    ButtonGroup group = new ButtonGroup();
    for (JToggleButton button : List.of(first, second, third)) {
      group.add(button);
    }
    first.setSelected(true);
    ArrowKeyGroup.link(List.of(first, second, third));
  }

  @Test
  void rightOrDown_picksTheNextButton() {
    // Action / Assertion
    press(first, KeyEvent.VK_RIGHT);
    assertTrue(second.isSelected());
    press(second, KeyEvent.VK_DOWN);
    assertTrue(third.isSelected());
  }

  @Test
  void leftOnTheFirst_wrapsToTheLast() {
    // Action
    press(first, KeyEvent.VK_LEFT);

    // Assertion
    assertTrue(third.isSelected());
  }

  @Test
  void buttonThatIsOff_isSkipped() {
    // Inputs
    second.setEnabled(false);

    // Action
    press(first, KeyEvent.VK_RIGHT);

    // Assertion
    assertTrue(third.isSelected());
  }

  private static void press(JToggleButton button, int key) {
    Keys.press(button, JComponent.WHEN_FOCUSED, KeyStroke.getKeyStroke(key, 0));
  }
}
