package org.accessgraph.view;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.Cursor;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;

import static org.junit.jupiter.api.Assertions.*;

/** Text that is only read must not look or act editable, and focus rings are for keyboard use only. */
class ReadOnlyTextAndFocusTest {
    private final JButton button = new JButton("Find route");

    @AfterEach
    void backToTheMouse() { Ui.noteInput(mouse(MouseEvent.MOUSE_PRESSED)); }

    @Test
    void textToBeReadTakesNoClicksNoFocusAndNoSelection() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JTextArea text = Ui.prose();
            text.setText("You board, change lines and exit only at stations the TTC confirms as accessible.");
            text.setSize(300, 80);

            assertFalse(text.isEditable());
            assertFalse(text.isFocusable(), "a click cannot put a text cursor in it");
            assertFalse(text.getCaret().isVisible());
            assertNull(text.getHighlighter(), "nothing can be shown as selected");
            assertEquals(Cursor.getDefaultCursor(), text.getCursor(), "the pointer does not turn into a text cursor");

            // Pressing and dragging across the words selects nothing and leaves no cursor behind.
            text.dispatchEvent(new MouseEvent(text, MouseEvent.MOUSE_PRESSED, 0, MouseEvent.BUTTON1_DOWN_MASK, 20, 20, 1,
                    false, MouseEvent.BUTTON1));
            text.dispatchEvent(new MouseEvent(text, MouseEvent.MOUSE_DRAGGED, 0, MouseEvent.BUTTON1_DOWN_MASK, 220, 40, 0,
                    false, MouseEvent.NOBUTTON));
            text.dispatchEvent(new MouseEvent(text, MouseEvent.MOUSE_RELEASED, 0, 0, 220, 40, 1, false, MouseEvent.BUTTON1));
            text.dispatchEvent(new MouseEvent(text, MouseEvent.MOUSE_CLICKED, 0, 0, 220, 40, 2, false, MouseEvent.BUTTON1));
            assertNull(text.getSelectedText());
            assertEquals(text.getSelectionStart(), text.getSelectionEnd());
            assertFalse(text.getCaret().isVisible());

            // The panels still set the text and move to its start without trouble.
            text.setText("Another message.");
            text.setCaretPosition(0);
            assertEquals("Another message.", text.getText());
            assertEquals("Another message.", text.getAccessibleContext().getAccessibleText().getAtIndex(
                    javax.accessibility.AccessibleText.SENTENCE, 0).trim(), "it can still be read out");
        });
    }

    @Test
    void aFocusRingIsShownOnlyToSomeoneUsingTheKeyboard() {
        // After a click, focus that moves by itself, as when a clicked button goes away, shows no ring.
        Ui.noteInput(mouse(MouseEvent.MOUSE_PRESSED));
        assertFalse(Ui.fromKeyboard(focus(FocusEvent.Cause.UNKNOWN)));
        assertFalse(Ui.fromKeyboard(focus(FocusEvent.Cause.ACTIVATION)));
        assertFalse(Ui.fromKeyboard(focus(FocusEvent.Cause.MOUSE_EVENT)));

        // Once a key is pressed the person is working from the keyboard and needs to see where they are.
        Ui.noteInput(new KeyEvent(button, KeyEvent.KEY_PRESSED, 0, 0, KeyEvent.VK_TAB, KeyEvent.CHAR_UNDEFINED));
        assertTrue(Ui.fromKeyboard(focus(FocusEvent.Cause.TRAVERSAL_FORWARD)));
        assertTrue(Ui.fromKeyboard(focus(FocusEvent.Cause.UNKNOWN)));
        assertFalse(Ui.fromKeyboard(focus(FocusEvent.Cause.MOUSE_EVENT)), "a click itself never shows one");

        // Moving the mouse or letting a button up changes nothing; pressing one does.
        Ui.noteInput(mouse(MouseEvent.MOUSE_MOVED));
        Ui.noteInput(mouse(MouseEvent.MOUSE_RELEASED));
        assertTrue(Ui.fromKeyboard(focus(FocusEvent.Cause.UNKNOWN)));
        Ui.noteInput(mouse(MouseEvent.MOUSE_PRESSED));
        assertFalse(Ui.fromKeyboard(focus(FocusEvent.Cause.UNKNOWN)));
        Ui.noteInput(new KeyEvent(button, KeyEvent.KEY_RELEASED, 0, 0, KeyEvent.VK_TAB, KeyEvent.CHAR_UNDEFINED));
        assertFalse(Ui.fromKeyboard(focus(FocusEvent.Cause.UNKNOWN)), "letting a key up is not using the keyboard");
    }

    private MouseEvent mouse(int kind) {
        return new MouseEvent(button, kind, 0, 0, 5, 5, 1, false, kind == MouseEvent.MOUSE_MOVED ? 0 : MouseEvent.BUTTON1);
    }

    private FocusEvent focus(FocusEvent.Cause cause) {
        return new FocusEvent(button, FocusEvent.FOCUS_GAINED, false, null, cause);
    }
}
