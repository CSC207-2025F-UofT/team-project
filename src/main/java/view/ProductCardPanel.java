package view;

import adapters.browse.ProductCard;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.GraphicsConfiguration;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

/**
 * Draws one product as a card: its image, loaded in the background, and its title. Used by
 * every screen that shows products in a grid, so they all look the same.
 */
final class ProductCardPanel {
    static final int CARD_WIDTH = 244;
    // The photo's height until it loads, and if it fails to load.
    private static final int CARD_PLACEHOLDER_HEIGHT = 300;
    // A very tall photo is cropped to this, so that one card cannot fill a whole column.
    private static final int CARD_MAX_IMAGE_HEIGHT = 2 * CARD_WIDTH;
    private static final int CARD_TITLE_PADDING = 12;
    private static final int CARD_TITLE_WIDTH = CARD_WIDTH - 2 * CARD_TITLE_PADDING;
    private static final int CARD_TITLE_LINES = 2;
    private static final int CARD_TITLE_HEIGHT = 36;
    // The smallest gap between columns, and between a column and the edge, before the grid
    // drops a column.
    private static final int GRID_MIN_GAP = 12;
    // The gap between a card and the one below it.
    private static final int GRID_CARD_GAP = 16;

    private ProductCardPanel() {
    }

    /**
     * Builds an empty panel that lays out cards in columns that fill its width, with equal gaps
     * between columns and at the edges, each card under the end of the shortest column. Add
     * cards with {@link JPanel#add(Component)}.
     *
     * @return the grid panel
     */
    static JPanel createGrid() {
        return new JPanel(new MasonryLayout(CARD_WIDTH, GRID_MIN_GAP, GRID_CARD_GAP));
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
        // The photo fills the top edge to edge; the card rounds its corners.
        RoundedPanel card = new RoundedPanel(new BorderLayout(), Theme.RADIUS);
        card.setRoundsChildren(true);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMinimumSize(new Dimension(CARD_WIDTH, 80));
        card.setMaximumSize(new Dimension(CARD_WIDTH, Integer.MAX_VALUE));

        JLabel imageLabel = new JLabel() {
            // Not opaque, so that when the photo arrives Swing repaints the whole card and the
            // card can round the photo's corners again; the background is painted here instead.
            @Override
            protected void paintComponent(Graphics graphics) {
                graphics.setColor(getBackground());
                graphics.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(graphics);
            }
        };
        imageLabel.setOpaque(false);
        imageLabel.setBackground(Theme.pastel(product.getId()));
        imageLabel.setForeground(Theme.MUTED);
        imageLabel.setFont(Theme.font(java.awt.Font.PLAIN, 12));
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        imageLabel.setVerticalAlignment(JLabel.CENTER);
        fixSize(imageLabel, CARD_WIDTH, CARD_PLACEHOLDER_HEIGHT);
        List<String> imageUrls = product.getImageUrls();
        if (imageUrls.isEmpty()) {
            imageLabel.setText("No image");
        } else {
            imageLabel.setText("Loading...");
            // The photo is the card's width and as tall as its shape makes it, so once it
            // arrives the card takes its height and the grid moves the cards below it.
            loadImage(imageUrls, imageLabel, CARD_WIDTH, CARD_MAX_IMAGE_HEIGHT, displayScale,
                    ProductImageIcon.Scaling.FIT_WIDTH, () -> {
                        if (imageLabel.getIcon() != null) {
                            fixSize(imageLabel, CARD_WIDTH, imageLabel.getIcon().getIconHeight());
                            card.revalidate();
                        }
                        onImageSettled.run();
                    });
        }

        String title = product.getTitle() == null ? "" : product.getTitle();
        JLabel titleLabel = new JLabel();
        titleLabel.setFont(Theme.font(java.awt.Font.PLAIN, 13));
        // Wrapped here, measured with the label's font, so a long title ends in "..." on the
        // last line instead of being cut off part-way through a line.
        FontMetrics metrics = titleLabel.getFontMetrics(titleLabel.getFont());
        List<String> lines = wrapTitle(title, metrics::stringWidth, CARD_TITLE_WIDTH,
                CARD_TITLE_LINES);
        StringBuilder html = new StringBuilder("<html>");
        for (int index = 0; index < lines.size(); index++) {
            html.append(index == 0 ? "" : "<br>").append(escapeHtml(lines.get(index)));
        }
        titleLabel.setText(html.append("</html>").toString());
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.setVerticalAlignment(JLabel.TOP);
        titleLabel.setToolTipText(title);
        fixSize(titleLabel, CARD_TITLE_WIDTH, CARD_TITLE_HEIGHT);

        // The title sits in its own strip under the photo, divided from it by a line.
        JPanel titleStrip = new JPanel(new BorderLayout());
        titleStrip.setOpaque(false);
        titleStrip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(10, CARD_TITLE_PADDING, 8, CARD_TITLE_PADDING)));
        titleStrip.add(titleLabel, BorderLayout.CENTER);
        card.add(imageLabel, BorderLayout.CENTER);
        card.add(titleStrip, BorderLayout.SOUTH);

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
     * placed in the given box. Shows "No image" if none loads. Call on the EDT.
     *
     * @param imageUrls the URLs to try, in order
     * @param imageLabel the label to show the image in
     * @param boxWidth the width of the box the image is shown in
     * @param boxHeight the height of the box the image is shown in
     * @param displayScale the value of {@link #displayScale(Component)} for the target screen
     * @param scaling whether the image is fitted inside the box or crops to fill it
     * @param onImageSettled called on the EDT once the image has loaded or failed
     */
    static void loadImage(List<String> imageUrls, JLabel imageLabel, int boxWidth, int boxHeight,
                          double displayScale, ProductImageIcon.Scaling scaling,
                          Runnable onImageSettled) {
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
                return ProductImageIcon.create(source, boxWidth, boxHeight, displayScale, scaling);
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

    /**
     * Breaks a title into at most {@code maxLines} lines no wider than {@code maxWidth}, between
     * words where possible. If it does not fit, the last line ends in "...".
     *
     * @param widthOf the drawn width of a piece of text, such as {@code FontMetrics::stringWidth}
     * @return the lines, empty for a blank title
     */
    static List<String> wrapTitle(String title, ToIntFunction<String> widthOf, int maxWidth,
                                  int maxLines) {
        List<String> lines = new ArrayList<>();
        String rest = title.trim().replaceAll("\\s+", " ");
        while (!rest.isEmpty() && lines.size() < maxLines) {
            boolean lastLine = lines.size() == maxLines - 1;
            if (widthOf.applyAsInt(rest) <= maxWidth) {
                lines.add(rest);
                return lines;
            }
            if (lastLine) {
                lines.add(withEllipsis(rest, widthOf, maxWidth));
                return lines;
            }
            int end = longestFittingPrefix(rest, widthOf, maxWidth);
            int space = rest.lastIndexOf(' ', end);
            // Break at the last space that fits; a single over-long word is broken mid-word.
            int breakAt = space > 0 ? space : Math.max(1, end);
            lines.add(rest.substring(0, breakAt).trim());
            rest = rest.substring(breakAt).trim();
        }
        return lines;
    }

    private static String withEllipsis(String text, ToIntFunction<String> widthOf, int maxWidth) {
        String ellipsis = "...";
        int end = longestFittingPrefix(text, widthOf, maxWidth - widthOf.applyAsInt(ellipsis));
        int space = text.lastIndexOf(' ', end);
        // Prefer to cut between words, unless that would drop most of the line.
        if (space > end / 2) {
            end = space;
        }
        return text.substring(0, end).trim() + ellipsis;
    }

    /** The length of the longest start of the text that is at most {@code maxWidth} wide. */
    private static int longestFittingPrefix(String text, ToIntFunction<String> widthOf,
                                            int maxWidth) {
        int length = 0;
        while (length < text.length()
                && widthOf.applyAsInt(text.substring(0, length + 1)) <= maxWidth) {
            length++;
        }
        return length;
    }

    static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
