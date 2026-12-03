package view;

import javax.swing.Icon;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * An image fitted inside a fixed-size box. It keeps as many pixels as the display draws, so it
 * stays sharp on scaled (high-DPI) displays without using more memory than needed.
 */
final class ProductImageIcon implements Icon {
    private final BufferedImage image;
    private final int boxWidth;
    private final int boxHeight;
    private final Dimension drawnSize;

    /**
     * @param displayScale device pixels per box pixel, for example 1.5 at 150% display scaling
     */
    ProductImageIcon(BufferedImage source, int boxWidth, int boxHeight, double displayScale) {
        this.boxWidth = boxWidth;
        this.boxHeight = boxHeight;
        this.drawnSize = fit(source.getWidth(), source.getHeight(), boxWidth, boxHeight);
        this.image = shrink(source,
                (int) Math.ceil(drawnSize.width * displayScale),
                (int) Math.ceil(drawnSize.height * displayScale));
    }

    /** Returns the largest size with the source's aspect ratio that fits inside the box. */
    static Dimension fit(int width, int height, int boxWidth, int boxHeight) {
        double scale = Math.min(boxWidth / (double) width, boxHeight / (double) height);
        return new Dimension(
                Math.max(1, (int) Math.round(width * scale)),
                Math.max(1, (int) Math.round(height * scale)));
    }

    /**
     * Shrinks towards the target size, at most halving each step, because a single large
     * reduction skips pixels and looks jagged. Never enlarges the source.
     */
    private static BufferedImage shrink(BufferedImage source, int targetWidth, int targetHeight) {
        BufferedImage current = source;
        while (current.getWidth() > targetWidth || current.getHeight() > targetHeight) {
            int width = Math.min(current.getWidth(),
                    Math.max(targetWidth, current.getWidth() / 2));
            int height = Math.min(current.getHeight(),
                    Math.max(targetHeight, current.getHeight() / 2));
            if (width == current.getWidth() && height == current.getHeight()) {
                break;
            }
            BufferedImage next = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = next.createGraphics();
            try {
                applyQualityHints(graphics);
                graphics.drawImage(current, 0, 0, width, height, null);
            } finally {
                graphics.dispose();
            }
            current = next;
        }
        return current;
    }

    private static void applyQualityHints(Graphics2D graphics) {
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
    }

    Dimension storedSize() {
        return new Dimension(image.getWidth(), image.getHeight());
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D copy = (Graphics2D) graphics.create();
        try {
            applyQualityHints(copy);
            copy.drawImage(image,
                    x + (boxWidth - drawnSize.width) / 2,
                    y + (boxHeight - drawnSize.height) / 2,
                    drawnSize.width, drawnSize.height, null);
        } finally {
            copy.dispose();
        }
    }

    @Override
    public int getIconWidth() {
        return boxWidth;
    }

    @Override
    public int getIconHeight() {
        return boxHeight;
    }
}
