package view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.event.MouseEvent;
import javax.swing.JButton;
import org.junit.jupiter.api.Test;

class UiStyleTest {
  @Test
  void buttonHighlightsOnHoverAndReturnsToNormalOnExit() {
    final JButton button = new JButton("Action");
    UiStyle.styleButton(button);

    button.dispatchEvent(
        new MouseEvent(
            button,
            MouseEvent.MOUSE_ENTERED,
            System.currentTimeMillis(),
            0,
            1,
            1,
            0,
            false));
    assertEquals(UiStyle.HOVER, button.getBackground());

    button.dispatchEvent(
        new MouseEvent(
            button,
            MouseEvent.MOUSE_EXITED,
            System.currentTimeMillis(),
            0,
            1,
            1,
            0,
            false));
    assertEquals(UiStyle.SURFACE, button.getBackground());
  }
}