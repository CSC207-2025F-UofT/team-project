package view;

import adapters.browse.ProductCard;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Draws one product as a card: its image, loaded in the background, and its title. Used by
 * every screen that shows products in a grid, so they all look the same.
 */
final class ProductCardPanel {
    static final int CARD_WIDTH = 244;
    static final int CARD_IMAGE_WIDTH = 220;
    // Fixed so that cards do not resize, and move their neighbours, when images arrive.
    static final int CARD_IMAGE_HEIGHT = 280;
    private static final int CARD_TITLE_HEIGHT = 48;

    private ProductCardPanel() {
    }

    /**
     * Device pixels per Swing pixel on the screen showing the given component. Call on the EDT.
     *
     * @param component a component on the screen the cards will be shown on
     * @return the display scale, such as 1.0 or 2.0
     */
    static double displayScale(Component component) {
        GraphicsConfiguration configuration = component.getGraphicsConfiguration();
        // Before the view is on a screen, assume 200% so that images are never blurry.
        return configuration == null ? 2.0 : configuration.getDefaultTransform().getScaleX();
    }

    /**
     * Builds a card for the product. Call on the EDT.
     *
     * @param product the product to show
     * @param displayScale the value of {@link #displayScale(Component)} for the target screen
     * @param onSelected called with the product ID when the card is clicked
     * @param onImageSettled called on the EDT once the image has loaded or failed
     * @return the card
     */
    static JPanel create(ProductCard product, double displayScale, Consumer<String> onSelected,
                         Runnable onImageSettled) {
        RoundedPanel card = new RoundedPanel(null, Theme.RADIUS);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setBorder(BorderFactory.createEmptyBorder(8, 8, 10, 8));
        card.setMinimumSize(new Dimension(CARD_WIDTH, 80));
        card.setMaximumSize(new Dimension(CARD_WIDTH, Integer.MAX_VALUE));

        JLabel imageLabel = new JLabel();
        imageLabel.setOpaque(true);
        imageLabel.setBackground(Theme.pastel(product.getId()));
        imageLabel.setForeground(Theme.MUTED);
        imageLabel.setFont(Theme.font(java.awt.Font.PLAIN, 12));
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        imageLabel.setVerticalAlignment(JLabel.CENTER);
        fixSize(imageLabel, CARD_IMAGE_WIDTH, CARD_IMAGE_HEIGHT);
        imageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        List<String> imageUrls = product.getImageUrls();
        if (imageUrls.isEmpty()) {
            imageLabel.setText("No image");
        } else {
            imageLabel.setText("Loading...");
            loadImage(imageUrls, imageLabel, CARD_IMAGE_WIDTH, CARD_IMAGE_HEIGHT, displayScale,
                    onImageSettled);
        }

        String title = product.getTitle() == null ? "" : product.getTitle();
        JLabel titleLabel = new JLabel();
        // Font first: the HTML layout, and so where lines wrap, is computed from it.
        titleLabel.setFont(Theme.font(java.awt.Font.PLAIN, 13));
        // Swing's HTML renderer scales CSS px by about 1.3, so 160px fills the 220px label.
        titleLabel.setText("<html><div style='width:160px'>"
                + escapeHtml(shortTitle(title)) + "</div></html>");
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.setVerticalAlignment(JLabel.TOP);
        titleLabel.setToolTipText(title);
        fixSize(titleLabel, CARD_IMAGE_WIDTH, CARD_TITLE_HEIGHT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(imageLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(titleLabel);

        MouseAdapter selectionListener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                onSelected.accept(product.getId());
            }

            @Override
            public void mouseEntered(MouseEvent event) {
                card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                card.setOutline(Theme.BRAND);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                // Moving between the card's own children also fires exit; stay highlighted.
                if (!card.contains(SwingUtilities.convertPoint(
                        event.getComponent(), event.getPoint(), card))) {
                    card.setCursor(Cursor.getDefaultCursor());
                    card.setOutline(Theme.BORDER);
                }
            }
        };
        card.addMouseListener(selectionListener);
        imageLabel.addMouseListener(selectionListener);
        titleLabel.addMouseListener(selectionListener);
        return card;
    }

    /**
     * Downloads the first image that loads, in the background, and shows it in the label
     * fitted inside the given box. Shows "No image" if none loads. Call on the EDT.
     *
     * @param imageUrls the URLs to try, in order
     * @param imageLabel the label to show the image in
     * @param boxWidth the width the image must fit in
     * @param boxHeight the height the image must fit in
     * @param displayScale the value of {@link #displayScale(Component)} for the target screen
     * @param onImageSettled called on the EDT once the image has loaded or failed
     */
    static void loadImage(List<String> imageUrls, JLabel imageLabel, int boxWidth, int boxHeight,
                          double displayScale, Runnable onImageSettled) {
        new SwingWorker<ProductImageIcon, Void>() {
            @Override
            protected ProductImageIcon doInBackground() throws IOException {
                IOException lastFailure = null;
                for (String imageUrl : imageUrls) {
                    try {
                        ProductImageIcon image = downloadAndScale(imageUrl);
                        if (image != null) {
                            return image;
                        }
                        lastFailure = new IOException("The image format is not supported");
                    } catch (IOException exception) {
                        lastFailure = exception;
                    } catch (IllegalArgumentException exception) {
                        lastFailure = new IOException("The image URL is invalid");
                    }
                }
                throw new IOException(
                        "All available image URLs failed or used an unsupported format",
                        lastFailure);
            }

            private ProductImageIcon downloadAndScale(String imageUrl) throws IOException {
                URLConnection connection = new URL(imageUrl).openConnection();
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(15000);
                connection.setRequestProperty("User-Agent",
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                                + "(KHTML, like Gecko) Chrome/120.0 Safari/537.36");
                connection.setRequestProperty("Accept",
                        "image/webp,image/jpeg,image/png,image/gif,image/bmp,*/*;q=0.8");
                BufferedImage source;
                try (InputStream input = connection.getInputStream()) {
                    source = ImageIO.read(input);
                }
                if (source == null) {
                    return null;
                }
                return new ProductImageIcon(source, boxWidth, boxHeight, displayScale);
            }

            @Override
            protected void done() {
                try {
                    ProductImageIcon image = get();
                    if (image == null) {
                        showImageFailure(imageLabel);
                    } else {
                        imageLabel.setText(null);
                        imageLabel.setIcon(image);
                        // The pastel only fills the wait; behind the photo it would tint the margins.
                        imageLabel.setBackground(Theme.SURFACE);
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showImageFailure(imageLabel);
                } catch (ExecutionException exception) {
                    showImageFailure(imageLabel);
                }
                onImageSettled.run();
            }
        }.execute();
    }

    private static void showImageFailure(JLabel imageLabel) {
        imageLabel.setIcon(null);
        imageLabel.setText("No image");
        imageLabel.setToolTipText("Image unavailable: all available image URLs failed to load.");
    }

    private static void fixSize(JComponent component, int width, int height) {
        Dimension size = new Dimension(width, height);
        component.setMinimumSize(size);
        component.setPreferredSize(size);
        component.setMaximumSize(size);
    }

    private static String shortTitle(String title) {
        if (title.length() <= 72) {
            return title;
        }
        return title.substring(0, 69) + "...";
    }

    static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
