package view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JButton;

/**
 * A flat button with rounded corners. It draws itself, so it looks the
 * same on every computer: filled with its background colour, a little
 * darker while the mouse is on it, and grey when it cannot be pressed.
 *
 * It can carry a smaller second line under its text (the map uses it
 * for "You are here" and "Closed today").
 *
 * Screens do not make these directly; they ask Theme for a button.
 */
public class RoundButton extends JButton {

    private static final int CORNER = 12;
    private static final int SIDE_PADDING = 18;
    private static final int TOP_PADDING = 9;

    /** The colour of the outline, or null for a button without one. */
    private final Color outline;
    private String subtitle = "";

    public RoundButton(String text, Color fill, Color textColor, Color outline) {
        super(text);
        this.outline = outline;
        setBackground(fill);
        setForeground(textColor);
        setFont(Theme.BOLD_FONT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // This class does all the drawing, so switch the standard drawing off.
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
    }

    /** Sets the smaller line under the text; empty for none. */
    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        if (isPreferredSizeSet()) {
            // A screen asked for a fixed size (the menu's column of buttons).
            return super.getPreferredSize();
        }
        FontMetrics textMetrics = getFontMetrics(getFont());
        int width = textMetrics.stringWidth(getText());
        int height = textMetrics.getHeight();
        if (!subtitle.isEmpty()) {
            FontMetrics subtitleMetrics = getFontMetrics(Theme.SMALL_FONT);
            width = Math.max(width, subtitleMetrics.stringWidth(subtitle));
            height = height + subtitleMetrics.getHeight();
        }
        return new Dimension(width + 2 * SIDE_PADDING, height + 2 * TOP_PADDING);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        g2.setColor(fillColor());
        g2.fillRoundRect(0, 0, width - 1, height - 1, CORNER, CORNER);
        if (outline != null) {
            g2.setColor(outline);
            g2.drawRoundRect(0, 0, width - 1, height - 1, CORNER, CORNER);
        }
        if (isFocusOwner()) {
            // So a player using the keyboard can see which button they are on.
            g2.setColor(new Color(95, 150, 220));
            g2.drawRoundRect(1, 1, width - 3, height - 3, CORNER, CORNER);
        }

        Color textColor = isEnabled() ? getForeground() : Theme.MUTED;
        FontMetrics textMetrics = g2.getFontMetrics(getFont());
        FontMetrics subtitleMetrics = g2.getFontMetrics(Theme.SMALL_FONT);
        int textHeight = textMetrics.getHeight();
        if (!subtitle.isEmpty()) {
            textHeight = textHeight + subtitleMetrics.getHeight();
        }
        int top = (height - textHeight) / 2;

        g2.setColor(textColor);
        g2.setFont(getFont());
        g2.drawString(getText(), (width - textMetrics.stringWidth(getText())) / 2,
                top + textMetrics.getAscent());
        if (!subtitle.isEmpty()) {
            g2.setFont(Theme.SMALL_FONT);
            g2.drawString(subtitle, (width - subtitleMetrics.stringWidth(subtitle)) / 2,
                    top + textMetrics.getHeight() + subtitleMetrics.getAscent());
        }
        g2.dispose();
    }

    /** The background colour for what the button is doing right now. */
    private Color fillColor() {
        if (!isEnabled()) {
            return Theme.DISABLED;
        }
        if (getModel().isPressed()) {
            return shade(getBackground(), 0.82);
        }
        if (getModel().isRollover()) {
            return shade(getBackground(), 0.92);
        }
        return getBackground();
    }

    /** The same colour, a little darker. */
    private static Color shade(Color color, double amount) {
        return new Color((int) (color.getRed() * amount), (int) (color.getGreen() * amount),
                (int) (color.getBlue() * amount));
    }
}
