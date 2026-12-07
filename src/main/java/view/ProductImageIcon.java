package view;

import javax.swing.Icon;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/**
 * An image shown in a box, either fitted inside a fixed-size box or scaled to the box's width
 * with a height that follows the image. It is resized once, when made, to exactly the pixels
 * the display draws, so it is sharp on scaled (high-DPI) displays and quick to repaint.
 */
final class ProductImageIcon implements Icon {
    /** How the image is sized to the box. */
    enum Scaling {
        /** The whole image shows, with empty bands where its shape differs from the box. */
        FIT,
        /**
         * The image is exactly the box's width and as tall as its shape makes it, so the icon's
         * height varies. Only an image taller than the box's height is cropped, evenly top and
         * bottom, to that height.
         */
        FIT_WIDTH
    }

    private final BufferedImage image;
    private final int boxWidth;
    private final int boxHeight;
    private final Dimension drawnSize;

    /**
     * Builds an icon that shows the whole image fitted inside the box.
     *
     * @param displayScale device pixels per box pixel, for example 1.5 at 150% display scaling
     */
    ProductImageIcon(BufferedImage source, int boxWidth, int boxHeight, double displayScale) {
        this(source, fit(source.getWidth(), source.getHeight(), boxWidth, boxHeight),
                boxWidth, boxHeight, displayScale);
    }

    private ProductImageIcon(BufferedImage source, Dimension drawnSize, int boxWidth,
                             int boxHeight, double displayScale) {
        this.boxWidth = boxWidth;
        this.boxHeight = boxHeight;
        this.drawnSize = drawnSize;
        // Exactly the screen pixels the image covers, so painting needs no resampling.
        this.image = resize(source,
                Math.max(1, (int) Math.round(drawnSize.width * displayScale)),
                Math.max(1, (int) Math.round(drawnSize.height * displayScale)));
    }

    /**
     * Builds an icon that shows the image in the box with the given scaling.
     *
     * @param boxHeight the box's height for {@link Scaling#FIT}; the tallest the image may be
     *                  for {@link Scaling#FIT_WIDTH}
     * @param displayScale device pixels per box pixel, for example 1.5 at 150% display scaling
     */
    static ProductImageIcon create(BufferedImage source, int boxWidth, int boxHeight,
                                   double displayScale, Scaling scaling) {
        if (scaling == Scaling.FIT) {
            return new ProductImageIcon(source, boxWidth, boxHeight, displayScale);
        }
        Dimension size = fitWidth(source.getWidth(), source.getHeight(), boxWidth, boxHeight);
        Rectangle crop = cropTo(source.getWidth(), source.getHeight(), size.width, size.height);
        return new ProductImageIcon(
                source.getSubimage(crop.x, crop.y, crop.width, crop.height),
                size, size.width, size.height, displayScale);
    }

    /**
     * Returns the size of an image scaled to exactly {@code boxWidth} wide, keeping its shape,
     * but no taller than {@code maxHeight}.
     */
    static Dimension fitWidth(int width, int height, int boxWidth, int maxHeight) {
        int scaledHeight = (int) Math.round(height * boxWidth / (double) width);
        return new Dimension(boxWidth, Math.max(1, Math.min(maxHeight, scaledHeight)));
    }

    /**
     * Returns the centred part of an image that has the box's shape, so that scaling it to the
     * box fills the box with nothing stretched.
     */
    static Rectangle cropTo(int width, int height, int boxWidth, int boxHeight) {
        if ((long) width * boxHeight > (long) height * boxWidth) {
            // Wider than the box: keep the full height and trim the sides.
            int cropWidth = Math.max(1, (int) Math.round(height * boxWidth / (double) boxHeight));
            return new Rectangle((width - cropWidth) / 2, 0, cropWidth, height);
        }
        // Taller than the box: keep the full width and trim the top and bottom.
        int cropHeight = Math.max(1, (int) Math.round(width * boxHeight / (double) boxWidth));
        return new Rectangle(0, (height - cropHeight) / 2, width, cropHeight);
    }

    /** Returns the largest size with the source's aspect ratio that fits inside the box. */
    static Dimension fit(int width, int height, int boxWidth, int boxHeight) {
        double scale = Math.min(boxWidth / (double) width, boxHeight / (double) height);
        return new Dimension(
                Math.max(1, (int) Math.round(width * scale)),
                Math.max(1, (int) Math.round(height * scale)));
    }

    /**
     * Resizes to exactly the target size, once, with high-quality resampling, so that painting
     * is a plain pixel copy. A large reduction is done in steps that at most halve the size,
     * because a single large reduction skips pixels and looks jagged.
     */
    private static BufferedImage resize(BufferedImage source, int targetWidth, int targetHeight) {
        BufferedImage current = source;
        while (current.getWidth() / 2 >= targetWidth && current.getHeight() / 2 >= targetHeight) {
            current = draw(current, current.getWidth() / 2, current.getHeight() / 2);
        }
        // Always drawn once more: this also turns any decoder's image type into one that
        // Java2D copies quickly.
        return draw(current, targetWidth, targetHeight);
    }

    private static BufferedImage draw(BufferedImage source, int width, int height) {
        BufferedImage target = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D graphics = target.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            graphics.drawImage(source, 0, 0, width, height, null);
        } finally {
            graphics.dispose();
        }
        return target;
    }

    Dimension storedSize() {
        return new Dimension(image.getWidth(), image.getHeight());
    }

    /**
     * Paints the image. On the screen it was made for, this copies its pixels one to one, which
     * is fast enough to repaint many images while scrolling; resampling on every paint was not.
     */
    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D copy = (Graphics2D) graphics.create();
        try {
            int left = x + (boxWidth - drawnSize.width) / 2;
            int top = y + (boxHeight - drawnSize.height) / 2;
            AffineTransform transform = copy.getTransform();
            boolean onlyScaledAndMoved = transform.getShearX() == 0 && transform.getShearY() == 0;
            if (onlyScaledAndMoved
                    && Math.round(drawnSize.width * transform.getScaleX()) == image.getWidth()
                    && Math.round(drawnSize.height * transform.getScaleY()) == image.getHeight()) {
                // Work in device pixels, so the stored pixels land on the screen's pixels as is.
                copy.setTransform(AffineTransform.getTranslateInstance(
                        Math.round(transform.getTranslateX() + left * transform.getScaleX()),
                        Math.round(transform.getTranslateY() + top * transform.getScaleY())));
                copy.drawImage(image, 0, 0, null);
            } else {
                // A screen with another scale, such as after moving the window: scale cheaply.
                copy.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                copy.drawImage(image, left, top, drawnSize.width, drawnSize.height, null);
            }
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
