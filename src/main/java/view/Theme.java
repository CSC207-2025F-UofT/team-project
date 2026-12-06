package view;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.font.TextAttribute;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The app's look: one palette, one type scale and shared styling helpers, so every screen
 * looks the same. Call {@link #install()} once, before any Swing component is created.
 */
public final class Theme {
    // Neutrals, tinted cool so they sit well on the blue page.
    /** The page behind cards: a pale baby blue. */
    public static final Color BACKGROUND = new Color(0xE9F4FC);
    public static final Color SURFACE = Color.WHITE;
    public static final Color BORDER = new Color(0xD9E3EB);
    public static final Color BORDER_HOVER = new Color(0xA9BBC8);
    public static final Color TEXT = new Color(0x1A1D21);
    public static final Color MUTED = new Color(0x6B7480);
    public static final Color SUBTLE_FILL = new Color(0xEDF1F4);

    // Baby blue: the brand colour, for main actions, the current page, focus and hover.
    /** The logo's baby blue, for decoration (the logo dot, outlines, highlights). */
    public static final Color BRAND = new Color(0x7CC8F0);
    /** Fill of main buttons; {@link #ON_ACCENT} text stays readable on it. */
    public static final Color ACCENT = new Color(0x8ED0F2);
    public static final Color ACCENT_HOVER = new Color(0x74C3EC);
    public static final Color ACCENT_PRESSED = new Color(0x5AB4E4);
    public static final Color ACCENT_TINT = new Color(0xDCEFFB);
    /** Dark navy text for use on baby-blue fills (about 8:1 contrast). */
    public static final Color ON_ACCENT = new Color(0x0B2E4A);
    /** A deeper blue for links and blue text on white (about 5:1 contrast). */
    public static final Color ACCENT_TEXT = new Color(0x1F6FA8);

    /** Soft colours that product images sit on while they load, one picked per product. */
    private static final Color[] PASTELS = {
        new Color(0xFCE4EC),   // blush
        new Color(0xDDF0FB),   // sky
        new Color(0xE0F5EC),   // mint
        new Color(0xECE6FA),   // lavender
        new Color(0xFFF4D6),   // butter
    };

    public static final Color SUCCESS = ACCENT_TEXT;
    public static final Color ERROR = new Color(0xB3261E);
    public static final Color ERROR_FILL = new Color(0xFBEAE8);

    public static final int RADIUS = 12;

    /*
     * Three weights give the heavy, Pinterest-like feel: semibold body text, bold controls and
     * black (extra heavy) headings. Windows ships each weight as its own family; elsewhere the
     * first available fallback is used and Java makes it bold where needed.
     */
    private static final List<String> BODY_FONTS =
            Arrays.asList("Segoe UI Semibold", "Helvetica Neue", "Arial");
    private static final List<String> STRONG_FONTS =
            Arrays.asList("Segoe UI", "Helvetica Neue", "Arial");
    private static final List<String> DISPLAY_FONTS =
            Arrays.asList("Segoe UI Black", "Helvetica Neue", "Arial Black", "Arial");
    /** Extra letter spacing, as a fraction of the font size, for a wider look. */
    private static final float TRACKING = 0.02f;
    private static final int BASE_FONT_SIZE = 14;
    private static Font bodyFont = new Font(Font.SANS_SERIF, Font.PLAIN, BASE_FONT_SIZE);
    private static Font strongFont = new Font(Font.SANS_SERIF, Font.BOLD, BASE_FONT_SIZE);
    private static Font displayFont = new Font(Font.SANS_SERIF, Font.BOLD, BASE_FONT_SIZE);

    private Theme() {
    }

    /** Sets the look and feel and the global colors and fonts. Call on the EDT. */
    public static void install() {
        bodyFont = pickFont(BODY_FONTS, Font.PLAIN, "Segoe UI Semibold");
        strongFont = pickFont(STRONG_FONTS, Font.BOLD, null);
        displayFont = pickFont(DISPLAY_FONTS, Font.BOLD, "Segoe UI Black");
        FontUIResource base = new FontUIResource(bodyFont);
        // FlatLaf derives every component's font and focus color from these.
        UIManager.put("defaultFont", base);
        FlatLaf.setGlobalExtraDefaults(Collections.singletonMap("@accentColor", hex(ACCENT)));
        if (!FlatLightLaf.setup()) {
            useSystemLookAndFeel(base);
        }

        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Component.borderColor", new ColorUIResource(BORDER));
        UIManager.put("Component.disabledBorderColor", new ColorUIResource(BORDER));
        UIManager.put("Component.focusedBorderColor", new ColorUIResource(BRAND));
        UIManager.put("Component.focusColor", new ColorUIResource(ACCENT_TINT));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.track", new ColorUIResource(BACKGROUND));
        UIManager.put("ScrollBar.showButtons", false);
        UIManager.put("CheckBox.icon.selectedBackground", new ColorUIResource(ACCENT));
        UIManager.put("CheckBox.icon.selectedBorderColor", new ColorUIResource(ACCENT));
        UIManager.put("CheckBox.icon.checkmarkColor", new ColorUIResource(ON_ACCENT));
        ColorUIResource background = new ColorUIResource(BACKGROUND);
        UIManager.put("Panel.background", background);
        UIManager.put("OptionPane.background", background);
        UIManager.put("Viewport.background", new ColorUIResource(BACKGROUND));
        UIManager.put("ScrollPane.background", background);
        UIManager.put("CheckBox.background", new ColorUIResource(SURFACE));
        UIManager.put("Label.foreground", new ColorUIResource(TEXT));
        UIManager.put("ToolTip.background", new ColorUIResource(TEXT));
        UIManager.put("ToolTip.foreground", new ColorUIResource(SURFACE));
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 8, 6, 8));
    }

    /** Fallback when FlatLaf cannot be installed: the platform look with the app font. */
    private static void useSystemLookAndFeel(FontUIResource base) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                 | UnsupportedLookAndFeelException exception) {
            return;   // the default look and feel still works
        }
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            if (UIManager.get(key) instanceof FontUIResource) {
                UIManager.put(key, base);
            }
        }
    }

    private static String hex(Color color) {
        return String.format("#%06x", color.getRGB() & 0xffffff);
    }

    /** Returns the app font at the given size: semibold for PLAIN, bold for BOLD. */
    public static Font font(int style, float size) {
        return (style == Font.BOLD ? strongFont : bodyFont).deriveFont(size);
    }

    /**
     * A pastel colour for the given key. The same key always gets the same colour, so a card
     * keeps its colour when the grid is rebuilt.
     */
    public static Color pastel(String key) {
        int hash = key == null ? 0 : key.hashCode();
        return PASTELS[Math.floorMod(hash, PASTELS.length)];
    }

    /** Returns the extra-heavy font used for titles and the brand name. */
    public static Font display(float size) {
        return displayFont.deriveFont(size);
    }

    /** A filled, dark button for the main action on a screen. */
    public static <T extends AbstractButton> T primary(T button) {
        return styleButton(button, RoundedButtonUI.Variant.PRIMARY);
    }

    /** An outlined button for secondary actions. */
    public static <T extends AbstractButton> T secondary(T button) {
        return styleButton(button, RoundedButtonUI.Variant.SECONDARY);
    }

    /** A borderless text button, for navigation and low-emphasis actions. */
    public static <T extends AbstractButton> T ghost(T button) {
        return styleButton(button, RoundedButtonUI.Variant.GHOST);
    }

    /** Orange text with no outline, for links such as "Sign up". */
    public static <T extends AbstractButton> T link(T button) {
        return styleButton(button, RoundedButtonUI.Variant.LINK);
    }

    /** Creates a primary button with the given text. */
    public static JButton primaryButton(String text) {
        return primary(new JButton(text));
    }

    /** Creates a secondary button with the given text. */
    public static JButton secondaryButton(String text) {
        return secondary(new JButton(text));
    }

    /** Creates a ghost button with the given text. */
    public static JButton ghostButton(String text) {
        return ghost(new JButton(text));
    }

    private static <T extends AbstractButton> T styleButton(T button,
                                                            RoundedButtonUI.Variant variant) {
        button.setUI(new RoundedButtonUI(variant));
        button.setFont(font(Font.BOLD, BASE_FONT_SIZE));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /** Gives a text field a rounded outline and comfortable padding. */
    public static <T extends JTextField> T field(T field) {
        field.setFont(font(Font.PLAIN, 15));
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setCaretColor(TEXT);
        // The look and feel draws the rounded outline and focus ring around this margin.
        field.setMargin(new Insets(6, 8, 6, 8));
        return field;
    }

    /** Large bold text for page titles. */
    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(display(28));
        label.setForeground(TEXT);
        return label;
    }

    /** Bold text for section headings. */
    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(display(18));
        label.setForeground(TEXT);
        return label;
    }

    /** Small grey text for labels and hints. */
    public static JLabel caption(String text) {
        JLabel label = new JLabel(text);
        return caption(label);
    }

    /** Makes an existing label small and grey. */
    public static JLabel caption(JLabel label) {
        label.setFont(font(Font.PLAIN, 12));
        label.setForeground(MUTED);
        return label;
    }

    /** Removes a scroll pane's default border and matches its background to the page. */
    public static JScrollPane flatScroll(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    /**
     * Returns the first installed family from the list, with letter spacing added. A family
     * that is itself a heavy weight (the given name) is used plain; any other gets the style.
     */
    private static Font pickFont(List<String> families, int style, String heavyFamily) {
        List<String> available = Arrays.asList(GraphicsEnvironment
                .getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        String chosen = Font.SANS_SERIF;
        for (String family : families) {
            if (available.contains(family)) {
                chosen = family;
                break;
            }
        }
        int chosenStyle = chosen.equals(heavyFamily) ? Font.PLAIN : style;
        Map<TextAttribute, Object> attributes = new HashMap<>();
        attributes.put(TextAttribute.TRACKING, TRACKING);
        return new Font(chosen, chosenStyle, BASE_FONT_SIZE).deriveFont(attributes);
    }
}
