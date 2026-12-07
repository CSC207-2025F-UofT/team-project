package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseWheelEvent;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import org.junit.jupiter.api.Test;

class ResumeFormLayoutTest {
  private final JTextArea area = new JTextArea(4, 20);
  private final JScrollPane inner = ResumeFormLayout.nestedScrollPane(area);
  private final JScrollPane form;

  ResumeFormLayoutTest() {
    JPanel column = new JPanel();
    column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
    column.add(inner);
    for (int index = 0; index < 60; index++) {
      column.add(new JLabel("Row " + index));
    }
    form = new JScrollPane(column);
    form.setSize(300, 200);
  }

  private void layOut() {
    // Outside a window validate() does nothing, so lay every container out by hand. Twice, as
    // showing a scroll bar can change the space left for the rest.
    layOutTree(form);
    layOutTree(form);
  }

  private static void layOutTree(Container container) {
    container.doLayout();
    for (Component child : container.getComponents()) {
      if (child instanceof Container) {
        layOutTree((Container) child);
      }
    }
  }

  private MouseWheelEvent wheel(double rotation) {
    return new MouseWheelEvent(inner, MouseWheelEvent.MOUSE_WHEEL, 0L, 0, 5, 5, 5, 5, 0, false,
        MouseWheelEvent.WHEEL_UNIT_SCROLL, 3, (int) Math.signum(rotation), rotation);
  }

  private static int position(JScrollPane pane) {
    return pane.getVerticalScrollBar().getValue();
  }

  @Test
  void textAreasAreWrappedSoTheyPassScrollingOn() {
    JPanel cell = ResumeFormLayout.labeled("Summary", new JTextArea(), "Summary");
    JScrollPane wrapped = ResumeViewTestSupport.all(cell, JScrollPane.class).get(0);

    assertFalse(wrapped.isWheelScrollingEnabled());
    assertEquals(new JScrollPane().getMouseWheelListeners().length + 1,
        wrapped.getMouseWheelListeners().length);
  }

  @Test
  void boxWithRoomToSpareScrollsTheForm() {
    area.setText("Short summary");
    layOut();

    ResumeFormLayout.scrollOrPassOn(inner, wheel(3));

    assertTrue(position(form) > 0, "the form should scroll");
    assertEquals(0, position(inner));
  }

  @Test
  void boxWithMoreTextScrollsItselfFirstThenTheForm() {
    area.setText("line\n".repeat(40));
    layOut();

    ResumeFormLayout.scrollOrPassOn(inner, wheel(3));
    assertTrue(position(inner) > 0, "the box should scroll its own text first");
    assertEquals(0, position(form));

    JScrollBar bar = inner.getVerticalScrollBar();
    bar.setValue(bar.getMaximum());
    ResumeFormLayout.scrollOrPassOn(inner, wheel(3));
    assertTrue(position(form) > 0, "at the end of its text the box hands over to the form");
  }

  @Test
  void scrollingUpAtTheTopOfTheBoxScrollsTheFormUp() {
    area.setText("Short summary");
    layOut();
    form.getVerticalScrollBar().setValue(100);

    ResumeFormLayout.scrollOrPassOn(inner, wheel(-3));

    assertTrue(position(form) < 100);
  }

  @Test
  void smallTrackpadMovementsStillScrollTheBox() {
    area.setText("line\n".repeat(40));
    layOut();

    ResumeFormLayout.scrollOrPassOn(inner, wheel(0.05));

    assertTrue(position(inner) > 0);
  }

  @Test
  void eventsWithoutMovementAndLoneBoxesAreIgnored() {
    layOut();
    ResumeFormLayout.scrollOrPassOn(inner, wheel(0));
    assertEquals(0, position(form));

    JScrollPane alone = ResumeFormLayout.nestedScrollPane(new JTextArea("text"));
    alone.setSize(100, 100);
    layOutTree(alone);
    layOutTree(alone);
    ResumeFormLayout.scrollOrPassOn(alone, new MouseWheelEvent(alone,
        MouseWheelEvent.MOUSE_WHEEL, 0L, 0, 5, 5, 5, 5, 0, false,
        MouseWheelEvent.WHEEL_UNIT_SCROLL, 3, 1, 1.0));
    assertEquals(0, position(alone));
  }
}
