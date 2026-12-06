package view;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;

/**
 * Loads images for the Explore page.
 * An image path is either a resource path (for mock posts) or a file path (for uploaded posts).
 */
final class ImageLoader {

    private static final String PLACEHOLDER_RESOURCE = "/explore/images/placeholder.png";
    private static final Color PLACEHOLDER_COLOR = new Color(200, 200, 200);
    private static final int PLACEHOLDER_WIDTH = 400;
    private static final int PLACEHOLDER_HEIGHT = 300;

    private ImageLoader() {
    }

    /**
     * Loads the image at the given path, first as a resource and then as a file.
     * @param path The resource path or file path of the image.
     * @return The image, or null if it cannot be found or read.
     */
    static BufferedImage load(String path) {
        if (path == null || path.isEmpty()) {
            return null;
        }
        try {
            final URL resource = ImageLoader.class.getResource(path);
            if (resource != null) {
                return ImageIO.read(resource);
            }
            final File file = new File(path);
            if (file.isFile()) {
                return ImageIO.read(file);
            }
        }
        catch (IOException ex) {
            return null;
        }
        return null;
    }

    /**
     * Gets the placeholder shown when a photo cannot be loaded.
     * Uses the placeholder image in the resources, or a plain grey box if it is missing.
     * @return The placeholder image.
     */
    static BufferedImage placeholder() {
        final BufferedImage image = load(PLACEHOLDER_RESOURCE);
        if (image != null) {
            return image;
        }
        final BufferedImage box = new BufferedImage(PLACEHOLDER_WIDTH, PLACEHOLDER_HEIGHT,
                BufferedImage.TYPE_INT_RGB);
        final Graphics2D graphics = box.createGraphics();
        graphics.setColor(PLACEHOLDER_COLOR);
        graphics.fillRect(0, 0, PLACEHOLDER_WIDTH, PLACEHOLDER_HEIGHT);
        graphics.dispose();
        return box;
    }
}
