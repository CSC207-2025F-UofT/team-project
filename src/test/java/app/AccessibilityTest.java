package app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import view.Theme;

/**
 * Checks the accessibility rules from SCRUM-48 on every screen, with the app's real look
 * installed, so the fonts are the ones users see.
 */
class AccessibilityTest {

  /** The smallest text size the app may use. */
  private static final float MIN_TEXT_SIZE = 13f;

  /** The usual minimum contrast for readable text. */
  private static final double MIN_CONTRAST = 4.5;

  private static LookAndFeel previous;

  @BeforeAll
  static void installTheme() {
    previous = UIManager.getLookAndFeel();
    Theme.install();
  }

  @AfterAll
  static void restoreLook() throws UnsupportedLookAndFeelException {
    UIManager.setLookAndFeel(previous);
  }

  // ---- Text size ----

  @Test
  void everyScreen_hasNoTextSmallerThan13pt() {
    // Inputs
    AppBuilder builder = AppBuilderTest.withEveryFeature(
        new AppBuilder(new AppConfig(AppConfig.DataMode.FAKE)));

    // Action
    List<String> tooSmall = new ArrayList<>();
    for (Component screen : builder.getCardPanel().getComponents()) {
      collectSmallText(screen, screen.getName(), tooSmall);
    }

    // Assertion
    assertEquals(List.of(), tooSmall);
    builder.close();
  }

  @Test
  void textStyles_areAtLeast13pt() {
    // Action / Assertion
    assertTrue(Theme.small("x").getFont().getSize2D() >= MIN_TEXT_SIZE);
    assertTrue(Theme.footnote("x").getFont().getSize2D() >= MIN_TEXT_SIZE);
    assertTrue(UIManager.getFont("Label.font").getSize2D() >= MIN_TEXT_SIZE);
  }

  // ---- Accessible names ----

  @Test
  void everyScreen_namesEveryControl() {
    // Inputs
    AppBuilder builder = AppBuilderTest.withEveryFeature(
        new AppBuilder(new AppConfig(AppConfig.DataMode.FAKE)));

    // Action
    List<String> unnamed = new ArrayList<>();
    for (Component screen : builder.getCardPanel().getComponents()) {
      collectUnnamedControls(screen, screen.getName(), unnamed);
    }

    // Assertion
    assertEquals(List.of(), unnamed);
    builder.close();
  }

  // ---- Contrast ----

  @Test
  void textColours_meetTheMinimumContrastOnEveryBackground() {
    // Action / Assertion
    for (Color background :
        List.of(Theme.BACKGROUND, Theme.SURFACE, Theme.INPUT, Theme.RAISED)) {
      for (Color text : List.of(Theme.TEXT, Theme.MUTED, Theme.FAINT, Theme.UP, Theme.DOWN)) {
        double contrast = contrast(text, background);
        assertTrue(contrast >= MIN_CONTRAST,
            String.format("%s on %s is only %.2f:1", hex(text), hex(background), contrast));
      }
    }
  }

  // ---- Helpers ----

  /** Adds every piece of text under {@code root} that is smaller than 13 pt. */
  private static void collectSmallText(Component root, String screen, List<String> tooSmall) {
    if (root.getFont() != null && root.getFont().getSize2D() < MIN_TEXT_SIZE
        && showsText(root)) {
      tooSmall.add(screen + ": " + describe(root) + " is " + root.getFont().getSize2D() + " pt");
    }
    if (root instanceof JTable table && table.getTableHeader() != null) {
      collectSmallText(table.getTableHeader(), screen, tooSmall);
    }
    if (root instanceof Container container) {
      for (Component child : container.getComponents()) {
        collectSmallText(child, screen, tooSmall);
      }
    }
  }

  /** Adds every control under {@code root} that a screen reader would have no name for. */
  private static void collectUnnamedControls(
      Component root, String screen, List<String> unnamed) {
    // Parts the look draws inside a scroll bar, combo box or text field (arrows, the clear
    // button) can't take keyboard focus, so a screen reader never lands on them.
    if (isControl(root) && root.isFocusable()) {
      String name = ((javax.swing.JComponent) root).getAccessibleContext().getAccessibleName();
      if (name == null || name.isBlank()) {
        unnamed.add(screen + ": " + describe(root));
      }
    }
    if (root instanceof Container container) {
      for (Component child : container.getComponents()) {
        collectUnnamedControls(child, screen, unnamed);
      }
    }
  }

  /** Whether a component is something the user types in, picks from or clicks. */
  private static boolean isControl(Component c) {
    return c instanceof javax.swing.AbstractButton
        || c instanceof javax.swing.text.JTextComponent
        || c instanceof javax.swing.JComboBox
        || c instanceof JTable;
  }

  /** Whether a component draws text with its own font, rather than only holding others. */
  private static boolean showsText(Component c) {
    return c instanceof JLabel
        || c instanceof javax.swing.AbstractButton
        || c instanceof javax.swing.text.JTextComponent
        || c instanceof javax.swing.JComboBox
        || c instanceof JTable
        || c instanceof javax.swing.table.JTableHeader;
  }

  private static String describe(Component c) {
    String text = c instanceof JLabel label ? label.getText()
        : c instanceof javax.swing.AbstractButton button ? button.getText() : null;
    return c.getClass().getSimpleName() + (text == null ? "" : " \"" + text + "\"");
  }

  /** The WCAG contrast ratio between two colours, from 1:1 to 21:1. */
  private static double contrast(Color a, Color b) {
    double la = luminance(a);
    double lb = luminance(b);
    return (Math.max(la, lb) + 0.05) / (Math.min(la, lb) + 0.05);
  }

  private static double luminance(Color c) {
    return 0.2126 * channel(c.getRed()) + 0.7152 * channel(c.getGreen())
        + 0.0722 * channel(c.getBlue());
  }

  private static double channel(int value) {
    double v = value / 255.0;
    return v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
  }

  private static String hex(Color c) {
    return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
  }
}
