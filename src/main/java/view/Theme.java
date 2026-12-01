package view;

import java.awt.Color;
import java.awt.Font;
import java.util.Collections;
import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

/**
 * The look of the whole application: soft pastel blue and green, white rounded cards and pill
 * buttons. {@link #install()} sets it as the default for every Swing component, so each view gets
 * the same style without styling itself.
 */
public final class Theme {

  /** Pastel sky blue, used to fill buttons, badges and the banner. */
  public static final Color SKY = new Color(0xBFDDF5);

  /** A stronger blue for headings and numbers on light backgrounds. */
  public static final Color SKY_DARK = new Color(0x2F6F9F);

  /** The pale mint at the bottom of the window background gradient. */
  public static final Color SKY_FADE = new Color(0xDDF3E8);

  /** Pastel mint green, used to fill the main call-to-action buttons. */
  public static final Color MINT = new Color(0xBDE8D0);

  /** A stronger green for highlights such as the border of a voted idea. */
  public static final Color MINT_DARK = new Color(0x3E9F76);

  /** Pastel butter yellow, for a small highlight such as the top-ranked badge. */
  public static final Color BUTTER = new Color(0xFFE9A8);

  /** A very light blue-white, the background of every screen. */
  public static final Color BACKGROUND = new Color(0xF3F9FB);

  /** White, for cards and input fields. */
  public static final Color CARD = Color.WHITE;

  /** Dark slate blue, the text colour. */
  public static final Color INK = new Color(0x24425E);

  /** A soft blue-grey for borders and separators. */
  public static final Color MIST = new Color(0xD5E6EE);

  /** Green for success messages. */
  public static final Color SUCCESS = new Color(0x2E7D4F);

  /** Red for error messages. */
  public static final Color ERROR = new Color(0xC0392B);

  private static final String FONT_FAMILY = "SansSerif";
  private static final int FIELD_PADDING = 6;
  private static final int FIELD_ARC = 14;

  private Theme() {}

  /** Makes the pastel theme the default look. Call it once, before any view is created. */
  public static void install() {
    try {
      UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
    } catch (ClassNotFoundException
        | InstantiationException
        | IllegalAccessException
        | UnsupportedLookAndFeelException ex) {
      // The default look still works; it just will not have the pastel styling.
      return;
    }
    for (Object key : Collections.list(UIManager.getDefaults().keys())) {
      final Object value = UIManager.get(key);
      if (value instanceof FontUIResource) {
        final FontUIResource font = (FontUIResource) value;
        UIManager.put(key, new FontUIResource(FONT_FAMILY, Font.PLAIN, font.getSize() + 1));
      }
    }
    UIManager.put("control", BACKGROUND);
    UIManager.put("Panel.background", new ColorUIResource(BACKGROUND));
    UIManager.put("OptionPane.background", new ColorUIResource(BACKGROUND));
    UIManager.put("Label.foreground", new ColorUIResource(INK));
    UIManager.put("Button.background", new ColorUIResource(SKY));
    UIManager.put("Button.foreground", new ColorUIResource(INK));
    UIManager.put("ButtonUI", PillButtonUI.class.getName());
    UIManager.put("TextField.background", new ColorUIResource(CARD));
    UIManager.put("TextField.foreground", new ColorUIResource(INK));
    UIManager.put("PasswordField.background", new ColorUIResource(CARD));
    UIManager.put("ComboBox.background", new ColorUIResource(CARD));
    UIManager.put("ComboBox.foreground", new ColorUIResource(INK));
    UIManager.put("ComboBox.selectionBackground", new ColorUIResource(SKY));
    UIManager.put("ComboBox.selectionForeground", new ColorUIResource(INK));
    UIManager.put("ComboBoxUI", RoundedComboBoxUI.class.getName());
    UIManager.put("ScrollBarUI", SlimScrollBarUI.class.getName());
    UIManager.put("ComboBox.buttonBackground", new ColorUIResource(SKY));
    UIManager.put("ComboBox.buttonShadow", new ColorUIResource(SKY));
    UIManager.put("ComboBox.buttonDarkShadow", new ColorUIResource(SKY));
    UIManager.put("ComboBox.buttonHighlight", new ColorUIResource(SKY));
    UIManager.put("ScrollPane.background", new ColorUIResource(BACKGROUND));
    UIManager.put("ScrollBar.thumb", new ColorUIResource(SKY));
    UIManager.put("ScrollBar.track", new ColorUIResource(BACKGROUND));
    final RoundedBorder fieldBorder = new RoundedBorder(MIST, FIELD_ARC, FIELD_PADDING);
    UIManager.put("ScrollPane.border", new RoundedBorder(MIST, FIELD_ARC, 2));
    UIManager.put("Separator.foreground", new ColorUIResource(MIST));
    UIManager.put("Separator.background", new ColorUIResource(BACKGROUND));
    UIManager.put("OptionPane.background", new ColorUIResource(CARD));
    UIManager.put("OptionPane.messageForeground", new ColorUIResource(INK));
    UIManager.put("OptionPane.messageFont", new FontUIResource(FONT_FAMILY, Font.PLAIN, 14));
    UIManager.put("PopupMenu.background", new ColorUIResource(CARD));
    UIManager.put("PopupMenu.border", new RoundedBorder(MIST, FIELD_ARC, 4));
    UIManager.put("MenuItem.background", new ColorUIResource(CARD));
    UIManager.put("MenuItem.foreground", new ColorUIResource(INK));
    UIManager.put("MenuItem.selectionBackground", new ColorUIResource(SKY));
    UIManager.put("MenuItem.selectionForeground", new ColorUIResource(INK));
    UIManager.put("TextField.border", fieldBorder);
    UIManager.put("PasswordField.border", fieldBorder);
  }

  /**
   * Makes a button the call-to-action style: pastel mint with dark bold text.
   *
   * @param button the button to style
   */
  public static void accent(AbstractButton button) {
    button.setBackground(MINT);
    button.setForeground(INK);
    button.setFont(button.getFont().deriveFont(Font.BOLD));
  }

  /**
   * Makes a button the secondary style: pastel sky blue with dark bold text.
   *
   * @param button the button to style
   */
  public static void secondary(AbstractButton button) {
    button.setBackground(SKY);
    button.setForeground(INK);
    button.setFont(button.getFont().deriveFont(Font.BOLD));
  }

  /**
   * Makes a label a heading: bold, larger and in the strong blue.
   *
   * @param label the label to style
   * @param size the font size in points
   */
  public static void heading(JLabel label, float size) {
    label.setFont(label.getFont().deriveFont(Font.BOLD, size));
    label.setForeground(SKY_DARK);
  }
}
