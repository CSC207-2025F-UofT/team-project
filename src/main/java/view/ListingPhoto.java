package view;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.SwingWorker;

/** Saves reference photos and displays local or bundled listing photos. */
final class ListingPhoto {
    private static final Path DIRECTORY = Path.of(System.getProperty("user.home"), ".pawportal", "breed-photos");
    private static final String REFERENCE_LABEL = "TheCatAPI reference";
    private static final String RESOURCE_PREFIX = "classpath:";

    private static final int CACHE_SIZE = 300;
    /** Photos already cut to a box, so filtering or coming back to the gallery does not decode them again. */
    private static final java.util.Map<String, ImageIcon> FILLED_CACHE =
            new java.util.LinkedHashMap<>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(java.util.Map.Entry<String, ImageIcon> eldest) {
                    return size() > CACHE_SIZE;
                }
            };

    private ListingPhoto() {
    }

    private static ImageIcon cached(String key) {
        synchronized (FILLED_CACHE) {
            return FILLED_CACHE.get(key);
        }
    }

    private static void remember(String key, ImageIcon icon) {
        synchronized (FILLED_CACHE) {
            FILLED_CACHE.put(key, icon);
        }
    }

    static Path saveReference(byte[] photo) throws IOException {
        Files.createDirectories(DIRECTORY);
        final Path path = DIRECTORY.resolve(UUID.randomUUID() + ".img");
        try {
            Files.write(path, photo);
        } catch (IOException exception) {
            discard(path);
            throw exception;
        }
        return path;
    }

    static void discard(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException exception) {
            // The listing was not changed. The unused file can be removed later.
        }
    }

    static boolean isReference(String path) {
        return !path.isBlank() && path.startsWith(DIRECTORY.toString() + java.io.File.separator);
    }

    static BufferedImage read(String path) throws IOException {
        if (path.startsWith(RESOURCE_PREFIX)) {
            try (InputStream resource = ListingPhoto.class.getResourceAsStream(
                    path.substring(RESOURCE_PREFIX.length()))) {
                return resource == null ? null : ImageIO.read(resource);
            }
        }
        return ImageIO.read(Path.of(path).toFile());
    }

    /**
     * Shows a photo that fills the whole width x height box. The photo is scaled until it covers the box and
     * the extra is cut off from the middle, so photos of any shape look the same size.
     */
    static void showFilled(JLabel label, String path, int width, int height) {
        show(label, path, width, height, true);
    }

    static void show(JLabel label, String path, int width, int height) {
        show(label, path, width, height, false);
    }

    static BufferedImage fillBox(BufferedImage image, int width, int height) {
        final double scale = Math.max((double) width / image.getWidth(), (double) height / image.getHeight());
        final int scaledWidth = Math.max(width, (int) Math.ceil(image.getWidth() * scale));
        final int scaledHeight = Math.max(height, (int) Math.ceil(image.getHeight() * scale));
        final BufferedImage box = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        final java.awt.Graphics2D graphics = box.createGraphics();
        graphics.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING,
                java.awt.RenderingHints.VALUE_RENDER_QUALITY);
        graphics.drawImage(image, (width - scaledWidth) / 2, (height - scaledHeight) / 2,
                scaledWidth, scaledHeight, null);
        graphics.dispose();
        return box;
    }

    private static void show(JLabel label, String path, int width, int height, boolean fill) {
        final Object request = new Object();
        label.putClientProperty(ListingPhoto.class, request);
        label.setIcon(null);
        label.setText(path.isBlank() ? "No photo yet" : "Loading photo…");
        label.getAccessibleContext().setAccessibleDescription(null);
        if (path.isBlank()) {
            return;
        }
        final String cacheKey = path + "|" + width + "x" + height;
        final ImageIcon ready = fill ? cached(cacheKey) : null;
        if (ready != null) {
            showIcon(label, path, ready);
            return;
        }
        new SwingWorker<ImageIcon, Void>() {
            @Override
            protected ImageIcon doInBackground() throws IOException {
                final BufferedImage image = read(path);
                if (image == null) {
                    return null;
                }
                if (fill) {
                    final ImageIcon filled = new ImageIcon(fillBox(image, width, height));
                    remember(cacheKey, filled);
                    return filled;
                }
                final double scale = Math.min((double) width / image.getWidth(), (double) height / image.getHeight());
                final int fittedWidth = Math.max(1, (int) (image.getWidth() * scale));
                final int fittedHeight = Math.max(1, (int) (image.getHeight() * scale));
                return new ImageIcon(image.getScaledInstance(fittedWidth, fittedHeight, Image.SCALE_SMOOTH));
            }

            @Override
            protected void done() {
                if (label.getClientProperty(ListingPhoto.class) != request) {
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
        final String caption = isReference(path) ? REFERENCE_LABEL : "";
        label.setText(caption);
        label.setIcon(icon);
        label.getAccessibleContext().setAccessibleDescription(caption);
    }
}
