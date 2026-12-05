package view;

import org.junit.jupiter.api.Test;

import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.*;

class DishDetailsTest {
    @Test
    void recipeKeepsParagraphsAndLiteralText() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JTextArea instructions = DishDetailsDialog.instructionText("Mix A & B.\r\n\r\nCook <5 minutes.\rServe.");
            assertEquals("Mix A & B.\n\nCook <5 minutes.\nServe.", instructions.getText());
            assertTrue(instructions.getLineWrap());
            assertFalse(instructions.isEditable());
            assertEquals("", DishDetailsDialog.instructionText(null).getText());
        });
    }
}
