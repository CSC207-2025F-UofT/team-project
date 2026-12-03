package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.HierarchyBoundsAdapter;
import java.awt.event.HierarchyEvent;
import java.awt.image.BufferedImage;

/**
 * Shows an image scaled to fit, keeping its proportions.
 * The image is drawn from the original at full screen resolution, so it stays sharp on high-DPI screens.
 * By default the preview grows with the window; it can also be given a fixed size.
 */
class ImagePreview extends JComponent {

    private static final double WIDTH_RATIO = 0.6;
    private static final double HEIGHT_RATIO = 0.45;
    private static final int MIN_WIDTH = 320;
    private static final int MIN_HEIGHT = 200;

    private final Dimension fixedSize;
    private BufferedImage image;
    private String message;

    /**
     * Creates an empty ImagePreview whose size grows with the window.
     */
    ImagePreview() {
        this(null);
    }

    /**
     * Creates an empty ImagePreview with a fixed size, e.g. for thumbnails.
     * @param width The width of the preview.
     * @param height The height of the preview.
     */
    ImagePreview(int width, int height) {
        this(new Dimension(width, height));
    }

    /**
     * Creates an empty ImagePreview.
     * @param fixedSize The fixed size of the preview, or null to grow with the window.
     */
    private ImagePreview(Dimension fixedSize) {
        this.fixedSize = fixedSize;
        setBorder(BorderFactory.createLineBorder(Color.GRAY));
        // Recalculate the size whenever the window is resized.
        addHierarchyBoundsListener(new HierarchyBoundsAdapter() {
            @Override
            public void ancestorResized(HierarchyEvent evt) {
                revalidate();
                repaint();
            }
        });
    }

    /**
     * Shows the given image.
     * @param image The image to show.
     */
    void setImage(BufferedImage image) {
        this.image = image;
        this.message = null;
        repaint();
    }

    /**
     * Shows a message instead of an image.
     * @param message The message to show.
     */
    void setMessage(String message) {
        this.image = null;
        this.message = message;
        repaint();
    }

    /**
     * Removes the image and the message.
     */
    void clear() {
        this.image = null;
        this.message = null;
        repaint();
    }

    /**
     * Gets the preferred size: the fixed size if one was given, otherwise a part of the window size,
     * so the preview is larger in full screen.
     * @return The preferred size of the preview.
     */
    @Override
    public Dimension getPreferredSize() {
        if (fixedSize != null) {
            return new Dimension(fixedSize);
        }
        final Window window = SwingUtilities.getWindowAncestor(this);
        if (window == null) {
            return new Dimension(MIN_WIDTH, MIN_HEIGHT);
        }
        return new Dimension(
                Math.max(MIN_WIDTH, (int) (window.getWidth() * WIDTH_RATIO)),
                Math.max(MIN_HEIGHT, (int) (window.getHeight() * HEIGHT_RATIO)));
    }

    /**
     * Gets the maximum size. A fixed-size preview never stretches, e.g. inside a BoxLayout.
     * @return The maximum size of the preview.
     */
    @Override
    public Dimension getMaximumSize() {
        if (fixedSize != null) {
            return new Dimension(fixedSize);
        }
        return super.getMaximumSize();
    }

    /**
     * Draws the background if the preview is opaque, then the image scaled to fit,
     * or the message, in the middle of the preview.
     * @param graphics The graphics to draw with.
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        final Graphics2D g = (Graphics2D) graphics.create();
        final Insets insets = getInsets();
        final int areaWidth = getWidth() - insets.left - insets.right;
        final int areaHeight = getHeight() - insets.top - insets.bottom;

        // An opaque preview fills its background, e.g. black behind photos of space.
        if (isOpaque()) {
            g.setColor(getBackground());
            g.fillRect(insets.left, insets.top, areaWidth, areaHeight);
        }

        if (image != null) {
            final double scale = Math.min(1.0, Math.min(
                    (double) areaWidth / image.getWidth(), (double) areaHeight / image.getHeight()));
            final int width = (int) (image.getWidth() * scale);
            final int height = (int) (image.getHeight() * scale);
            final int x = insets.left + (areaWidth - width) / 2;
            final int y = insets.top + (areaHeight - height) / 2;
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(image, x, y, width, height, null);
        }
        else if (message != null) {
            g.setColor(getForeground());
            g.setFont(getFont());
            final FontMetrics metrics = g.getFontMetrics();
            final int x = insets.left + (areaWidth - metrics.stringWidth(message)) / 2;
            final int y = insets.top + (areaHeight + metrics.getAscent() - metrics.getDescent()) / 2;
            g.drawString(message, x, y);
        }
        g.dispose();
    }
}
