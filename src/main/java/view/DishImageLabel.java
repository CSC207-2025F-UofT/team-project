package view;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.concurrent.ExecutionException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.SwingWorker;

/** Loads a recipe photo while its card or details window is on screen. */
final class DishImageLabel extends JLabel {
    private static final int TIMEOUT_MILLIS = 5000;

    private final String imageUrl;
    private final int imageWidth;
    private final int imageHeight;
    private SwingWorker<ImageIcon, Void> imageLoader;

    /**
     * Sets the preview dimensions and initial placeholder before a photo is loaded.
     *
     * @param imageUrl recipe photo URL when available
     * @param imageWidth target photo width in pixels
     * @param imageHeight target photo height in pixels
     */
    DishImageLabel(String imageUrl, int imageWidth, int imageHeight) {
        super(imageUrl == null || imageUrl.isBlank() ? "No Image" : "Loading image…");
        this.imageUrl = imageUrl;
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
    }

    /** Starts loading the recipe image when the label becomes displayable. */
    @Override
    public void addNotify() {
        super.addNotify();
        if (imageUrl == null || imageUrl.isBlank() || getIcon() != null || imageLoader != null) {
            return;
        }
        setText("Loading image…");
        imageLoader =
                new SwingWorker<>() {
                    /**
                     * Downloads and scales the recipe photo off the Swing event thread.
                     *
                     * @return the scaled recipe icon
                     * @throws IOException if the photo cannot be read or decoded
                     */
                    @Override
                    protected ImageIcon doInBackground() throws IOException {
                        URLConnection connection = new URL(imageUrl).openConnection();
                        connection.setConnectTimeout(TIMEOUT_MILLIS);
                        connection.setReadTimeout(TIMEOUT_MILLIS);
                        try (InputStream input = connection.getInputStream()) {
                            BufferedImage image = ImageIO.read(input);
                            if (image == null) {
                                throw new IOException("Unsupported image");
                            }
                            return new ImageIcon(
                                    image.getScaledInstance(
                                            imageWidth, imageHeight, Image.SCALE_SMOOTH));
                        }
                    }

                    /**
                     * Displays the loaded image or a failure message if the request still belongs
                     * to this label.
                     */
                    @Override
                    protected void done() {
                        if (isCancelled() || imageLoader != this) {
                            return;
                        }
                        try {
                            setIcon(get());
                            setText(null);
                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                        } catch (ExecutionException ex) {
                            setText("Image unavailable");
                        }
                    }
                };
        imageLoader.execute();
    }

    /** Cancels the pending image request when the label leaves the display. */
    @Override
    public void removeNotify() {
        if (imageLoader != null) {
            imageLoader.cancel(true);
            imageLoader = null;
        }
        super.removeNotify();
    }
}
