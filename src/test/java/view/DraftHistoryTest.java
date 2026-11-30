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
      press(field, "ctrl Z");
      assertEquals("first second ", field.getText());
      press(field, "ctrl Z");
      assertEquals("first ", field.getText());
      press(field, "ctrl shift Z");
      assertEquals("first second ", field.getText());
      field.append("new phrase");
      assertFalse(controls.redo.isEnabled());
      press(field, "ctrl Z");
      assertEquals("first second ", field.getText());
    });
  }

  private static void press(JTextArea field, String keys) {
    Object action = field.getInputMap().get(javax.swing.KeyStroke.getKeyStroke(keys));
    field.getActionMap().get(action).actionPerformed(null);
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
