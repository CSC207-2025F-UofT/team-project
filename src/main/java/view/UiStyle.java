package view;

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.border.Border;

/** Shared workspace palette and interaction styling for Swing controls. */
public final class UiStyle {
  /** General application background. */
  static final Color APP_BACKGROUND = new Color(229, 235, 231);
  /** Background for toolbars and panels. */
  static final Color PANEL_BACKGROUND = new Color(240, 244, 241);
  /** Background for input and list surfaces. */
  static final Color SURFACE = new Color(252, 253, 252);
  /** Primary text color. */
  static final Color TEXT = new Color(39, 51, 47);
  /** Secondary text color. */
  static final Color MUTED_TEXT = new Color(101, 114, 108);
  /** Default separator and control border. */
  static final Color BORDER = new Color(160, 176, 166);
  /** Background surrounding the PDF page. */
  static final Color DESK = new Color(211, 217, 214);
  /** Button hover and list selection background. */
  static final Color HOVER = new Color(194, 230, 216);
  /** Accent color for active buttons. */
  static final Color ACCENT = new Color(24, 105, 88);
  /** Accent color for hovered active buttons. */
  static final Color ACCENT_HOVER = new Color(14, 80, 68);
  /** Accent color while a button is pressed. */
  static final Color ACCENT_PRESSED = new Color(9, 63, 54);
  /** Vertical inset inside button borders. */
  private static final int BUTTON_VERTICAL_INSET = 5;
  /** Horizontal inset inside button borders. */
  private static final int BUTTON_HORIZONTAL_INSET = 10;

  private UiStyle() { }

  /** Installs defaults before building the application window. */
  public static void install() {
    UIManager.put("Panel.background", PANEL_BACKGROUND);
    UIManager.put("Label.foreground", TEXT);
    UIManager.put("Button.background", SURFACE);
    UIManager.put("Button.foreground", TEXT);
    UIManager.put("TextField.background", SURFACE);
    UIManager.put("TextField.foreground", TEXT);
    UIManager.put("TextArea.background", SURFACE);
    UIManager.put("TextArea.foreground", TEXT);
    UIManager.put("List.background", SURFACE);
    UIManager.put("List.foreground", TEXT);
    UIManager.put("List.selectionBackground", HOVER);
    UIManager.put("List.selectionForeground", TEXT);
    UIManager.put("TabbedPane.selected", SURFACE);
    UIManager.put("TabbedPane.contentAreaColor", SURFACE);
    UIManager.put("TabbedPane.darkShadow", BORDER);
    UIManager.put("TabbedPane.light", PANEL_BACKGROUND);
  }

  /**
   * Applies visible rollover, pressed, and selected states to a button.
   *
   * @param button button to style
   */
  static void styleButton(final AbstractButton button) {
    final Border normalBorder = buttonBorder(BORDER);
    button.setForeground(TEXT);
    button.setBackground(SURFACE);
    button.setBorder(normalBorder);
    button.setFocusPainted(false);
    button.setOpaque(true);
    button.setContentAreaFilled(true);
    button.setRolloverEnabled(true);
    button.addMouseListener(
        new MouseAdapter() {
          @Override
          public void mouseEntered(final MouseEvent event) {
            updateButton(button, true, false);
          }

          @Override
          public void mouseExited(final MouseEvent event) {
            updateButton(button, false, false);
          }
        });
    button.getModel()
        .addChangeListener(
            event ->
                updateButton(
                    button,
                    button.getModel().isRollover(),
                    button.getModel().isPressed()));
  }

  private static void updateButton(
      final AbstractButton button,
      final boolean hovered,
      final boolean pressed) {
    if (button.getModel().isSelected()) {
      button.setBackground(hovered ? ACCENT_HOVER : ACCENT);
      button.setForeground(Color.WHITE);
      button.setBorder(buttonBorder(hovered ? ACCENT_HOVER : ACCENT));
    } else if (pressed) {
      button.setBackground(ACCENT_PRESSED);
      button.setForeground(Color.WHITE);
      button.setBorder(buttonBorder(ACCENT_PRESSED));
    } else if (hovered) {
      button.setBackground(HOVER);
      button.setForeground(TEXT);
      button.setBorder(buttonBorder(ACCENT));
    } else {
      button.setBackground(SURFACE);
      button.setForeground(TEXT);
      button.setBorder(buttonBorder(BORDER));
    }
  }

  private static Border buttonBorder(final Color color) {
    return BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(color),
        BorderFactory.createEmptyBorder(
            BUTTON_VERTICAL_INSET,
            BUTTON_HORIZONTAL_INSET,
            BUTTON_VERTICAL_INSET,
            BUTTON_HORIZONTAL_INSET));
  }
}
