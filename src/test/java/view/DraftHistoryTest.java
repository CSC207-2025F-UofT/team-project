package view;

import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class DraftHistoryTest {
  @Test public void shortcutsUndoAndRedoOneTypedWordAtATime() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      JTextArea field = new JTextArea();
      DraftHistory controls = new DraftHistory(field);
      for (char character : "first second third".toCharArray()) {
        field.append(String.valueOf(character));
      }
      press(controls, field, "ctrl Z");
      assertEquals("first second ", field.getText());
      press(controls, field, "ctrl Z");
      assertEquals("first ", field.getText());
      press(controls, field, "ctrl shift Z");
      assertEquals("first second ", field.getText());
      field.append("new phrase");
      assertFalse(controls.redo.isEnabled());
      press(controls, field, "ctrl Z");
      assertEquals("first second ", field.getText());
    });
  }

  private static void press(HistoryControls controls, java.awt.Component field, String keys) {
    javax.swing.KeyStroke stroke = javax.swing.KeyStroke.getKeyStroke(keys);
    java.awt.event.KeyEvent event = new java.awt.event.KeyEvent(field,
        java.awt.event.KeyEvent.KEY_PRESSED, 1, stroke.getModifiers(), stroke.getKeyCode(), 'z');
    assertTrue(controls.handleShortcut(event));
    assertTrue(event.isConsumed());
  }

  @Test public void pageShortcutsFollowFocusAndSupportBothModifierKeys() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      JTextArea name = new JTextArea();
      DraftHistory typing = new DraftHistory(name);
      JTextArea pageEdits = new JTextArea();
      DraftHistory page = new DraftHistory(pageEdits);
      javax.swing.JPanel screen = new javax.swing.JPanel();
      javax.swing.JButton ordinaryButton = new javax.swing.JButton();
      screen.add(typing);
      screen.add(ordinaryButton);
      screen.add(name);
      page.bindShortcuts(screen);
      for (String modifier : new String[]{"meta", "ctrl"}) {
        name.append("name");
        pageEdits.append("set");
        press(page, name, modifier + " Z");
        assertEquals("", name.getText());
        assertEquals("set", pageEdits.getText());
        press(page, typing.undo, modifier + " shift Z");
        assertEquals("name", name.getText());
        press(page, ordinaryButton, modifier + " Z");
        assertEquals("", pageEdits.getText());
        press(page, new javax.swing.JTabbedPane(), modifier + " shift Z");
        assertEquals("set", pageEdits.getText());
        name.setText("");
        pageEdits.setText("");
        typing.reset();
        page.reset();
      }
    });
  }

  @Test public void tracksBothFieldsAndStartsFreshForTheNextCard() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      JTextArea question = new JTextArea("original");
      JTextArea answer = new JTextArea();
      DraftHistory controls = new DraftHistory(question, answer);
      question.append("?");
      answer.append("answer");
      controls.undo.doClick();
      assertEquals("", answer.getText());
      controls.undo.doClick();
      assertEquals("original", question.getText());
      controls.redo.doClick();
      assertEquals("original?", question.getText());
      question.append("!");
      assertFalse(controls.redo.isEnabled());
      controls.reset();
      assertFalse(controls.undo.isEnabled());
    });
  }
}
