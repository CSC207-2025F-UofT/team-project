package view;

import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * The OnlyFashion logo: the word "OnlyFashion" whose "O" is a clothes hanger, a ring with a
 * hook on top and a coloured dot in the middle. Drawn with Java 2D, so it stays sharp at any
 * size and needs no image files.
 */
public final class Wordmark extends JComponent {
    public static final String APP_NAME = "OnlyFashion";
    private static final String REST = APP_NAME.substring(1);
    private static final Color DOT = Theme.BRAND;

    // The mark's proportions, in units of the ring's radius.
    private static final double RING_STROKE = 0.42;
    private static final double HOOK_STROKE = 0.24;
    private static final double HOOK_TOP = 2.15;      // hook height above the ring's centre
    private static final double HOOK_HALF_WIDTH = 0.55;
    private static final double DOT_RADIUS = 0.2;
    private static final double GAP = 0.18;           // between the ring and the next letter

    private final Font font;

    /** @param fontSize the size of the letters, in points */
    public Wordmark(float fontSize) {
        this.font = Theme.display(fontSize);
        setOpaque(false);
        setFont(font);
    }

    /** Screen readers announce the logo as a label reading the app's name. */
    @Override
    public AccessibleContext getAccessibleContext() {
        if (accessibleContext == null) {
            accessibleContext = new AccessibleJComponent() {
                @Override
                public String getAccessibleName() {
                    return APP_NAME;
                }

                @Override
                public AccessibleRole getAccessibleRole() {
                    return AccessibleRole.LABEL;
                }
            };
        }
        return accessibleContext;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics metrics = getFontMetrics(font);
        double radius = radius(metrics);
        int width = (int) Math.ceil(radius * (2 + RING_STROKE + GAP) + metrics.stringWidth(REST));
        int height = (int) Math.ceil(radius * (HOOK_TOP + HOOK_STROKE) + capHeight(metrics) / 2
                + metrics.getDescent());
        return new Dimension(width, height);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            applyHints(g);
            FontMetrics metrics = g.getFontMetrics(font);
            double radius = radius(metrics);
            double centreX = radius * (1 + RING_STROKE / 2);
            double centreY = radius * (HOOK_TOP + HOOK_STROKE / 2);
            double baseline = centreY + capHeight(metrics) / 2;
            paintMark(g, centreX, centreY, radius);
            g.setColor(Theme.TEXT);
            g.setFont(font);
            g.drawString(REST, (float) (centreX + radius * (1 + RING_STROKE / 2 + GAP)),
                    (float) baseline);
        } finally {
            g.dispose();
        }
    }

    /**
     * Square images of the hanger mark alone, for the window and taskbar icon.
     *
     * @return the mark at several sizes, so the system can pick the sharpest
     */
    public static List<Image> iconImages() {
        List<Image> images = new ArrayList<>();
        for (int size : new int[] {16, 20, 24, 32, 40, 48, 64, 128, 256}) {
            images.add(iconImage(size));
        }
        return images;
    }

    private static BufferedImage iconImage(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            applyHints(g);
            // The mark is (HOOK_TOP + 1 + strokes) radii tall; fit that height in the square.
            double markHeight = HOOK_TOP + 1 + RING_STROKE / 2 + HOOK_STROKE / 2;
            double radius = size * 0.94 / markHeight;
            double top = (size - radius * markHeight) / 2;
            paintMark(g, size / 2.0, top + radius * (HOOK_TOP + HOOK_STROKE / 2), radius);
        } finally {
            g.dispose();
        }
        return image;
    }

    /** Draws the hanger: a ring centred on the point, with a hook rising from its top. */
    private static void paintMark(Graphics2D g, double centreX, double centreY, double radius) {
        g.setColor(Theme.TEXT);
        g.setStroke(new BasicStroke((float) (radius * RING_STROKE)));
        g.draw(new Ellipse2D.Double(centreX - radius, centreY - radius, radius * 2, radius * 2));

        // A short neck, then a curl that bends right, over the top and back down on the left.
        double w = radius * HOOK_HALF_WIDTH;
        Path2D hook = new Path2D.Double();
        hook.moveTo(centreX, centreY - radius);
        hook.lineTo(centreX, centreY - radius * 1.35);
        hook.curveTo(centreX, centreY - radius * 1.5,
                centreX + w, centreY - radius * 1.5,
                centreX + w, centreY - radius * 1.8);
        hook.curveTo(centreX + w, centreY - radius * 2.05,
                centreX + w * 0.55, centreY - radius * HOOK_TOP,
                centreX, centreY - radius * HOOK_TOP);
        hook.curveTo(centreX - w * 0.55, centreY - radius * HOOK_TOP,
                centreX - w, centreY - radius * 2.05,
                centreX - w, centreY - radius * 1.75);
        g.setStroke(new BasicStroke((float) (radius * HOOK_STROKE),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(hook);

        double dot = radius * DOT_RADIUS;
        g.setColor(DOT);
        g.fill(new Ellipse2D.Double(centreX - dot, centreY - dot, dot * 2, dot * 2));
    }

    /** The ring is as tall as a capital letter, so it sits on the baseline like an "O". */
    private static double radius(FontMetrics metrics) {
        return capHeight(metrics) / 2 / (1 + RING_STROKE / 2);
    }

    private static double capHeight(FontMetrics metrics) {
        return metrics.getAscent() * 0.72;
    }

    private static void applyHints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }
}
