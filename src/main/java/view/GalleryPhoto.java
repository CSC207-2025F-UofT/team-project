package view;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.SwingWorker;

/**
 * Use Case 3 (Browse and Filter Pets): shows a cat's photo on a gallery card and on the cat's detail page so that
 * every photo fills the same box, whatever its shape. Only {@link GalleryView} and {@link PetDetailView} use it.
 * The photo is scaled until it covers the box and the extra is cut off from the middle. Photos that were already
 * cut to size are remembered, so filtering or coming back to the gallery shows them at once.
 */
final class GalleryPhoto {
    private static final int CACHE_SIZE = 300;
    private static final Map<String, ImageIcon> CACHE = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, ImageIcon> eldest) {
            return size() > CACHE_SIZE;
        }
    };

    private GalleryPhoto() {
    }

    /**
     * Cuts a photo to exactly width x height: scaled up or down until it covers the box, then cropped around the
     * middle.
     *
     * @param image the photo
     * @param width the width of the box in pixels
     * @param height the height of the box in pixels
     * @return an image of exactly width x height
     */
    static BufferedImage fillBox(BufferedImage image, int width, int height) {
        final double scale = Math.max((double) width / image.getWidth(), (double) height / image.getHeight());
        final int scaledWidth = Math.max(width, (int) Math.ceil(image.getWidth() * scale));
        final int scaledHeight = Math.max(height, (int) Math.ceil(image.getHeight() * scale));
        final BufferedImage box = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        final Graphics2D graphics = box.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.drawImage(image, (width - scaledWidth) / 2, (height - scaledHeight) / 2,
                scaledWidth, scaledHeight, null);
        graphics.dispose();
        return box;
    }

    /**
     * Puts the photo in a label, filling a width x height box. The photo is read in the background; a label that
     * is asked for another photo meanwhile ignores the late result.
     *
     * @param label the label that shows the photo
     * @param path where the photo is, empty for no photo
     * @param width the width of the box in pixels
     * @param height the height of the box in pixels
     */
    static void show(JLabel label, String path, int width, int height) {
        final Object request = new Object();
        label.putClientProperty(GalleryPhoto.class, request);
        label.setIcon(null);
        label.setText(path.isBlank() ? "No photo yet" : "Loading photo…");
        label.getAccessibleContext().setAccessibleDescription(null);
        if (path.isBlank()) {
            return;
        }
        final String key = path + "|" + width + "x" + height;
        final ImageIcon ready = cached(key);
        if (ready != null) {
            showIcon(label, path, ready);
            return;
        }
        new SwingWorker<ImageIcon, Void>() {
            @Override
            protected ImageIcon doInBackground() throws IOException {
                final ImageIcon existing = cached(key);
                if (existing != null) {
                    return existing;
                }
                final BufferedImage image = ListingPhoto.read(path);
                if (image == null) {
                    return null;
                }
                final ImageIcon icon = new ImageIcon(fillBox(image, width, height));
                remember(key, icon);
                return icon;
            }

            @Override
            protected void done() {
                if (label.getClientProperty(GalleryPhoto.class) != request) {
                    return;
                }
                label.setText("Photo unavailable");
                try {
                    final ImageIcon icon = get();
                    if (icon != null) {
                        showIcon(label, path, icon);
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException exception) {
                    // The saved path may refer to a photo that was moved or removed.
                }
            }
        }.execute();
    }

    private static void showIcon(JLabel label, String path, ImageIcon icon) {
        final String caption = ListingPhoto.isReference(path) ? "TheCatAPI reference" : "";
        label.setText(caption);
        label.setIcon(icon);
        label.getAccessibleContext().setAccessibleDescription(caption);
    }

    private static ImageIcon cached(String key) {
        synchronized (CACHE) {
            return CACHE.get(key);
        }
    }

    private static void remember(String key, ImageIcon icon) {
        synchronized (CACHE) {
            CACHE.put(key, icon);
        }
    }
}
