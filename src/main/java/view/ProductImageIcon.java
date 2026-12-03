package view;

import javax.swing.Icon;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * An image fitted inside a fixed-size box. It keeps more pixels than the box measures, so it
 * stays sharp on scaled (high-DPI) displays.
 */
final class ProductImageIcon implements Icon {
    /** Stored pixels per box pixel; covers display scaling up to 200%. */
    private static final int PIXEL_DENSITY = 2;

    private final BufferedImage image;
    private final int boxWidth;
    private final int boxHeight;
    private final Dimension drawnSize;

    ProductImageIcon(BufferedImage source, int boxWidth, int boxHeight) {
        this.boxWidth = boxWidth;
        this.boxHeight = boxHeight;
        this.drawnSize = fit(source.getWidth(), source.getHeight(), boxWidth, boxHeight);
        this.image = shrink(source,
                drawnSize.width * PIXEL_DENSITY, drawnSize.height * PIXEL_DENSITY);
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
