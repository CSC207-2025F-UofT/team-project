package view;

import javax.swing.AbstractButton;
import javax.swing.ButtonModel;
import javax.swing.JComponent;
import javax.swing.BorderFactory;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

/**
 * Paints a flat, rounded button in one of the app's {@link Variant}s, replacing the
 * platform's button look. Swing's pluggable UI delegates are a Strategy: the button keeps its
 * behaviour and only its painting is swapped.
 */
final class RoundedButtonUI extends BasicButtonUI {
    /** How strongly a button stands out. */
    enum Variant { PRIMARY, SECONDARY, GHOST, LINK }

    /**
     * Client property: a {@link Float} from 0 to 1 for how opaque the button's fill is, so a
     * bar can fade the button's background with its own. The text is always drawn solid.
     */
    static final String FILL_ALPHA = "OnlyFashion.fillAlpha";
    private static final int ARC = 10;
    private final Variant variant;

    RoundedButtonUI(Variant variant) {
        this.variant = variant;
    }

    @Override
    public void installUI(JComponent component) {
        super.installUI(component);
        AbstractButton button = (AbstractButton) component;
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setRolloverEnabled(true);
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    @Override
    public Dimension getPreferredSize(JComponent component) {
        Dimension size = super.getPreferredSize(component);
        return new Dimension(size.width, Math.max(size.height, 34));
    }

    @Override
    public void paint(Graphics graphics, JComponent component) {
        AbstractButton button = (AbstractButton) component;
        ButtonModel model = button.getModel();
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = button.getWidth();
            int height = button.getHeight();
            boolean hover = model.isRollover() && button.isEnabled();
            boolean pressed = model.isArmed() && model.isPressed();
            Color fill = fillColor(hover, pressed, button.isSelected());
            Object fillAlpha = button.getClientProperty(FILL_ALPHA);
            if (fill != null) {
                if (fillAlpha instanceof Float) {
                    g.setComposite(AlphaComposite.getInstance(
                            AlphaComposite.SRC_OVER, (Float) fillAlpha));
                }
                g.setColor(fill);
                g.fillRoundRect(0, 0, width - 1, height - 1, ARC, ARC);
                g.setComposite(AlphaComposite.SrcOver);
            }
            if (variant == Variant.SECONDARY) {
                g.setColor(hover ? Theme.BRAND : Theme.BORDER);
                g.setStroke(new BasicStroke(1f));
                g.drawRoundRect(0, 0, width - 1, height - 1, ARC, ARC);
            }
        } finally {
            g.dispose();
        }
        super.paint(graphics, component);
    }

    @Override
    protected void paintText(Graphics graphics, AbstractButton button, Rectangle textRect,
                             String text) {
        FontMetrics metrics = button.getFontMetrics(button.getFont());
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        ButtonModel model = button.getModel();
        g.setColor(textColor(button.isEnabled(), model.isRollover(), button.isSelected()));
        g.setFont(button.getFont());
        g.drawString(text, textRect.x, textRect.y + metrics.getAscent());
    }

    private Color fillColor(boolean hover, boolean pressed, boolean selected) {
        switch (variant) {
            case PRIMARY:
                return pressed ? Theme.ACCENT_PRESSED : hover ? Theme.ACCENT_HOVER : Theme.ACCENT;
            case SECONDARY:
                return pressed ? Theme.ACCENT_TINT : Theme.SURFACE;
            case LINK:
                return pressed || hover ? Theme.ACCENT_TINT : null;
            default:
                if (selected) {
                    return Theme.ACCENT_TINT;
                }
                return pressed || hover ? Theme.SUBTLE_FILL : null;
        }
    }

    private Color textColor(boolean enabled, boolean hover, boolean selected) {
        if (!enabled) {
            return variant == Variant.PRIMARY ? new Color(0x5F87A3) : Theme.MUTED;
        }
        switch (variant) {
            case PRIMARY:
                return Theme.ON_ACCENT;
            case LINK:
                return Theme.ACCENT_TEXT;
            case SECONDARY:
                return hover ? Theme.ACCENT_TEXT : Theme.TEXT;
            default:
                return selected ? Theme.ACCENT_TEXT : Theme.TEXT;
        }
    }
}
