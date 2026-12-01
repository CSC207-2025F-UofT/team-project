package org.accessgraph.view;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.FocusEvent;
import java.awt.font.TextAttribute;
import java.util.Map;

/** The shared look: colours, type, and the small pieces every screen is assembled from. */
final class Ui {
    static final Color INK = new Color(0x1D1D1F);
    static final Color MUTED = new Color(0x5C5C61);
    static final Color ACCENT = new Color(0x0071E3);
    static final Color ERROR = new Color(0xC9111E);
    /** Marks stations the TTC confirms as accessible. */
    static final Color STATION = new Color(0x008932);
    /** Stands in for glass where there is no scene to blur, or when transparency is reduced. */
    static final Color PAPER = new Color(0xF2F2F5);
    static final Color HAIRLINE = new Color(60, 60, 67, 36);
    static final Color TRACK = new Color(118, 118, 128, 36);
    /** Switches that are off, field outlines and other quiet marks that still need to be seen. */
    static final Color OFF = new Color(0x8E8E93);

    private static final String FAMILY = installed(".AppleSystemUIFont", "Helvetica Neue", "Segoe UI");
    private static final String SEMIBOLD_FAMILY = installed("Segoe UI Semibold");
    private static final Map<?, ?> DESKTOP_TEXT = GraphicsEnvironment.isHeadless() ? null
            : (Map<?, ?>) Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");

    private Ui() { }

    private static String installed(String... names) {
        for (String name : names) {
            if (new Font(name, Font.PLAIN, 12).getFamily().equals(name)) { return name; }
        }
        return names.length == 1 ? null : Font.SANS_SERIF;
    }

    static Font font(int size, boolean bold) { return new Font(FAMILY, bold ? Font.BOLD : Font.PLAIN, size); }

    /** Between regular and bold, for controls and headings that should not shout. */
    static Font semibold(int size) {
        return SEMIBOLD_FAMILY == null ? font(size, true) : new Font(SEMIBOLD_FAMILY, Font.PLAIN, size);
    }

    /** Large type set slightly tighter, as display text is. */
    static Font display(int size) {
        return font(size, true).deriveFont(Map.of(TextAttribute.TRACKING, -0.02f));
    }

    /** True when the system property {@code accessgraph.reduceTransparency} asks for solid surfaces. */
    static boolean reduceTransparency() { return Boolean.getBoolean("accessgraph.reduceTransparency"); }

    /** Graphics set up for smooth shapes and text. The caller disposes it. */
    static Graphics2D smooth(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (DESKTOP_TEXT != null) { g.addRenderingHints(DESKTOP_TEXT); }
        return g;
    }

    /** A focus ring is shown for keyboard focus only; a click already shows where the pointer is. */
    static boolean fromKeyboard(FocusEvent event) { return event.getCause() != FocusEvent.Cause.MOUSE_EVENT; }

    static Color mix(Color from, Color to, double amount) {
        double share = Math.max(0, Math.min(1, amount));
        return new Color((int) Math.round(from.getRed() + (to.getRed() - from.getRed()) * share),
                (int) Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * share),
                (int) Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * share),
                (int) Math.round(from.getAlpha() + (to.getAlpha() - from.getAlpha()) * share));
    }

    static JLabel label(String text, int size, boolean bold) {
        JLabel label = new JLabel(text);
        label.setFont(font(size, bold));
        label.setForeground(INK);
        return label;
    }

    /** The heading at the top of a section. */
    static JLabel title(String text) {
        JLabel label = label(text, 20, true);
        label.setFont(display(20));
        label.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
        return label;
    }

    static JLabel caption(String text) {
        JLabel label = label(text, 12, false);
        label.setForeground(MUTED);
        label.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
        return label;
    }

    /** The small label above a group of controls. */
    static JLabel header(String text) {
        JLabel label = new JLabel(text);
        label.setFont(semibold(12));
        label.setForeground(MUTED);
        label.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        return label;
    }

    /** Read-only wrapped text that can still be selected and copied. */
    static JTextArea prose() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setFont(font(13, false));
        area.setForeground(INK);
        area.setSelectionColor(new Color(0, 113, 227, 70));
        area.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        return area;
    }

    /** A labelled row inside a card: the name on the left, its control filling the rest. */
    static JPanel row(String name, JComponent control, int nameWidth) {
        JLabel label = label(name, 14, false);
        label.setForeground(MUTED);
        label.setLabelFor(control);
        label.setPreferredSize(new Dimension(nameWidth, 34));
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 6));
        row.add(label, BorderLayout.WEST);
        row.add(control, BorderLayout.CENTER);
        return row;
    }

    /** A one-pixel divider between rows of a card, starting where the row text starts. */
    static JComponent hairline() {
        JComponent line = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(HAIRLINE);
                g.fillRect(14, 0, getWidth() - 14, 1);
            }
        };
        line.setPreferredSize(new Dimension(0, 1));
        return line;
    }

    /** A see-through scroll pane with a slim scroll bar, for content resting on glass. */
    static JScrollPane scroll(Component view) {
        JScrollPane pane = new JScrollPane(view, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pane.setBorder(null);
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        // Copying pixels to scroll would smear the glass showing through, so the view is repainted instead.
        pane.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        slim(pane.getVerticalScrollBar());
        return pane;
    }

    /** Replaces a scroll bar's arrows and track with a single slim thumb. */
    static void slim(JScrollBar bar) {
        bar.setUI(new SlimScrollBar());
        bar.setOpaque(false);
        bar.setUnitIncrement(18);
        bar.setPreferredSize(new Dimension(9, 0));
    }

    /** A small filled circle used as a status light beside a label. */
    static Icon dot(Color color) {
        return new Icon() {
            @Override public void paintIcon(Component component, Graphics graphics, int x, int y) {
                Graphics2D g = smooth(graphics);
                g.setColor(color);
                g.fillOval(x, y, 8, 8);
                g.dispose();
            }

            @Override public int getIconWidth() { return 8; }
            @Override public int getIconHeight() { return 8; }
        };
    }

    /** Styles the pieces Swing draws itself, such as tool tips. Call once before the window opens. */
    static void install() {
        UIManager.put("ToolTip.background", new ColorUIResource(Color.WHITE));
        UIManager.put("ToolTip.foreground", new ColorUIResource(INK));
        UIManager.put("ToolTip.font", new FontUIResource(font(12, false)));
        UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 0, 0, 40)), BorderFactory.createEmptyBorder(5, 9, 5, 9)));
    }

    private static final class SlimScrollBar extends BasicScrollBarUI {
        @Override protected JButton createDecreaseButton(int orientation) { return none(); }
        @Override protected JButton createIncreaseButton(int orientation) { return none(); }

        private static JButton none() {
            JButton button = new JButton();
            Dimension nothing = new Dimension(0, 0);
            button.setPreferredSize(nothing);
            button.setMinimumSize(nothing);
            button.setMaximumSize(nothing);
            return button;
        }

        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle bounds) { }

        @Override protected void paintThumb(Graphics graphics, JComponent c, Rectangle bounds) {
            if (bounds.isEmpty() || !scrollbar.isEnabled()) { return; }
            Graphics2D g = smooth(graphics);
            g.setColor(new Color(60, 60, 67, isThumbRollover() ? 150 : 90));
            g.fillRoundRect(bounds.x + 2, bounds.y + 2, bounds.width - 4, bounds.height - 4, 5, 5);
            g.dispose();
        }
    }
}
