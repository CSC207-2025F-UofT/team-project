package view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.FontUIResource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Tests the smallest-font rule in {@link Theme#install()}. The system's font size is set by
 * hand, so the Linux case (11 pt on the build server) can be checked on any computer.
 */
class ThemeFontTest {

  private static LookAndFeel previous;

  @BeforeAll
  static void installTheme() {
    previous = UIManager.getLookAndFeel();
    Theme.install();
  }

  @AfterEach
  void forgetTheFontSetByTheTest() {
    UIManager.put("defaultFont", null);
  }

  @AfterAll
  static void restoreLook() throws UnsupportedLookAndFeelException {
    UIManager.setLookAndFeel(previous);
  }

  @Test
  void smallSystemFont_isRaisedTo13_andEveryComponentFollows() {
    // Inputs: the font FlatLaf picks on Linux without a desktop's settings
    UIManager.put("defaultFont", new FontUIResource(Font.SANS_SERIF, Font.PLAIN, 11));

    // Action
    Theme.raiseDefaultFontTo(Theme.MIN_TEXT_SIZE);

    // Assertion
    assertEquals(13f, UIManager.getFont("defaultFont").getSize2D());
    assertEquals(13f, new JLabel("x").getFont().getSize2D());
    assertEquals(13f, new JTable().getFont().getSize2D());
  }

  @Test
  void largerSystemFont_isKept() {
    // Inputs: someone who chose bigger text in their system settings
    UIManager.put("defaultFont", new FontUIResource(Font.SANS_SERIF, Font.PLAIN, 16));

    // Action
    Theme.raiseDefaultFontTo(Theme.MIN_TEXT_SIZE);

    // Assertion
    assertEquals(16f, new JLabel("x").getFont().getSize2D());
  }
}
