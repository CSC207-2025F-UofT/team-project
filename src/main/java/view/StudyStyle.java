package view;

import java.awt.Color;
import java.awt.Font;
import javax.swing.*;

/** Shared typography and colors for the desktop workspace. */
public final class StudyStyle {
  static final Color INK = new Color(26, 61, 65);
  static final Color TEAL = new Color(26, 105, 100);

  private StudyStyle() { }

  public static void install() {
    try {
      UIManager.setLookAndFeel(new javax.swing.plaf.nimbus.NimbusLookAndFeel());
    } catch (UnsupportedLookAndFeelException ignored) {
      // Swing still supplies its platform defaults.
    }
    UIManager.put("control", new Color(245, 247, 244));
    UIManager.put("Button.background", new Color(209, 232, 228));
    UIManager.put("Button.textForeground", INK);
    UIManager.put("nimbusBase", new Color(135, 162, 159));
    UIManager.put("nimbusSelectionBackground", TEAL);
    UIManager.put("nimbusFocus", new Color(56, 147, 142));
    UIManager.put("defaultFont", new Font(Font.SANS_SERIF, Font.PLAIN, 14));
  }

  static JLabel heading(String text, int size) {
    JLabel label = new JLabel(text);
    label.setForeground(INK);
    label.setFont(label.getFont().deriveFont(Font.BOLD, (float) size));
    return label;
  }

  static void primary(JButton button) {
    button.setBackground(TEAL);
    button.setForeground(Color.WHITE);
  }

  static JTextArea statusArea(int columns) {
    JTextArea area = new JTextArea(2, columns);
    area.setOpaque(false);
    area.setEditable(false);
    area.setFocusable(false);
    area.setLineWrap(true);
    area.setWrapStyleWord(true);
    return area;
  }
}
