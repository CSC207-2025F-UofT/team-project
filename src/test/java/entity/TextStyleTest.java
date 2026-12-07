package entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test for TextStyle: toggling bold and italic, changing the font,
 * and each change leaves the other settings and the original object untouched
 */
class TextStyleTest {
    @Test
    void constructorStoreAllValues() {
        TextStyle style = new TextStyle(true, false, "Roboto");
        assertTrue(style.isBold());
        assertFalse(style.isItalic());
        assertEquals("Roboto", style.getFontFamily());
    }

    @Test
    void toggleBoldTurnsBoldOn() {
        TextStyle style = new TextStyle(false, false, "Serif");
        assertTrue(style.toggleBold().isBold());
    }

    @Test
    void toggleBoldTurnsBoldOff() {
        TextStyle style = new TextStyle(true, false, "Serif");
        assertFalse(style.toggleBold().isBold());
    }

    @Test
    void toggleBoldKeepsItalicAndFont() {
        TextStyle style = new TextStyle(false, true, "Roboto");
        TextStyle result = style.toggleBold();
        assertTrue(result.isItalic());
        assertEquals("Roboto", result.getFontFamily());
    }

    @Test
    void toggleItalicTurnsItalicOn() {
        TextStyle style = new TextStyle(false, false, "Serif");
        assertTrue(style.toggleItalic().isItalic());
    }

    @Test
    void toggleItalicTurnsItalicOff() {
        TextStyle style = new TextStyle(false, true, "Serif");
        assertFalse(style.toggleItalic().isItalic());
    }

    @Test
    void toggleItalicKeepsBoldAndFont() {
        TextStyle style = new TextStyle(true, false, "Roboto");
        TextStyle result = style.toggleItalic();
        assertTrue(result.isBold());
        assertEquals("Roboto", result.getFontFamily());
    }

    @Test
    void withFontChangesTheFont() {
        TextStyle style = new TextStyle(false, false, "Serif");
        assertEquals("Lobster", style.withFont("Lobster").getFontFamily());
    }

    @Test
    void withFontKeepsBoldAndItalic(){
        TextStyle style = new TextStyle(true, true, "Serif");
        TextStyle result = style.withFont("Lobster");
        assertTrue(result.isBold());
        assertTrue(result.isItalic());
    }

    @Test
    void togglingDoesNotChangeOriginalStyle(){
        TextStyle original = new TextStyle(false, false, "Serif");
        TextStyle toggled = original.toggleBold();
        assertNotSame(original, toggled);
        assertFalse(original.isBold());
    }
}
