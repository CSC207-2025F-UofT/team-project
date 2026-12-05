package view;

import adapters.browse.BrowseController;
import adapters.browse.BrowseState;
import adapters.browse.BrowseViewModel;
import adapters.browse.FilterForm;
import adapters.browse.ProductCard;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.event.ChangeListener;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public final class BrowseView extends JPanel implements PropertyChangeListener {
    public static final int BLOCK_SIZE = 20;
    private static final int COLUMN_COUNT = 4;
    private static final int CARD_IMAGE_WIDTH = 220;
    private static final int CARD_WIDTH = 244;
    // Fixed so that cards do not resize, and move their neighbours, when images arrive.
    private static final int CARD_IMAGE_HEIGHT = 280;
    private static final int CARD_TITLE_HEIGHT = 48;
    /** More products load when this many screen heights, or fewer, are left below the view. */
    private static final double LOAD_AHEAD_SCREENS = 1.5;

    private final BrowseViewModel viewModel;
    private final JScrollPane scrollPane;
    private final JPanel[] columns;
    private final JPanel statusPanel;
    private final JLabel statusLabel;
    private final JLabel noticeLabel;
    private final JButton retryButton;
    private final FilterPanel filterPanel = new FilterPanel(this::applyFilters);

    private BrowseController controller;
    private Consumer<String> onProductSelected = productId -> { };
    private int renderedCount;
    private int renderedSearchId;
    // Kept so that Retry ignores edits that have not been applied.
    private FilterForm appliedFilters = FilterForm.empty();
    private boolean requestInFlight;
    private boolean lastRequestWasFirst = true;
    private int lastBlockSize = BLOCK_SIZE;

    public BrowseView(BrowseViewModel viewModel) {
        super(new BorderLayout());
        this.viewModel = viewModel;

        JPanel columnsPanel = new JPanel();
        columnsPanel.setLayout(new BoxLayout(columnsPanel, BoxLayout.X_AXIS));
        columns = new JPanel[COLUMN_COUNT];
        for (int index = 0; index < COLUMN_COUNT; index++) {
            columns[index] = new JPanel();
            columns[index].setLayout(new BoxLayout(columns[index], BoxLayout.Y_AXIS));
            // Without this, columns of different heights are re-centred as cards are added.
            columns[index].setAlignmentY(TOP_ALIGNMENT);
            columns[index].setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));
            columnsPanel.add(columns[index]);
        }

        JPanel gridTop = new JPanel(new BorderLayout());
        gridTop.add(columnsPanel, BorderLayout.NORTH);
        // Shown after the cards, where the user is when the results run out.
        noticeLabel = new JLabel("", JLabel.CENTER);
        noticeLabel.setVerticalAlignment(JLabel.TOP);
        noticeLabel.setForeground(java.awt.Color.GRAY);
        noticeLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 24, 8));
        gridTop.add(noticeLabel, BorderLayout.CENTER);
        scrollPane = new JScrollPane(gridTop);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        ChangeListener scrollListener = event -> checkScrollPosition();
        scrollPane.getVerticalScrollBar().getModel().addChangeListener(scrollListener);
        add(scrollPane, BorderLayout.CENTER);

        statusPanel = new JPanel();
        statusPanel.setLayout(new BoxLayout(statusPanel, BoxLayout.X_AXIS));
        statusLabel = new JLabel();
        retryButton = new JButton("Retry");
        retryButton.addActionListener(event -> retryLastRequest());
        statusPanel.add(statusLabel);
        statusPanel.add(Box.createHorizontalStrut(8));
        statusPanel.add(retryButton);

        JPanel header = new JPanel(new BorderLayout());
        header.add(filterPanel, BorderLayout.NORTH);
        header.add(statusPanel, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);
        updateStatus(viewModel.getState());
        viewModel.addPropertyChangeListener(this);
    }

    private void applyFilters() {
        if (controller == null || requestInFlight) {
            return;
        }
        appliedFilters = filterPanel.getForm();
        loadInitialBlock();
    }

    public void setController(BrowseController controller) {
        this.controller = controller;
    }

    public void setOnProductSelected(Consumer<String> onProductSelected) {
        this.onProductSelected = onProductSelected == null
                ? productId -> { }
                : onProductSelected;
    }

    public void loadInitialBlock() {
        if (controller == null) {
            throw new IllegalStateException("Browse controller has not been set");
        }
        setRequestInFlight(true);
        lastRequestWasFirst = true;
        lastBlockSize = BLOCK_SIZE;
        controller.loadFirstBlock(BLOCK_SIZE, appliedFilters);
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        SwingUtilities.invokeLater(() -> {
            BrowseState state = viewModel.getState();
            appendNewCards(state);
            updateStatus(state);
            revalidate();
            // Lay out now, so that the scroll position check sees the new content height.
            validate();
            repaint();
            // Cleared after layout, so that scroll events during it cannot request more.
            setRequestInFlight(false);
            checkScrollPosition();
        });
    }

    private void appendNewCards(BrowseState state) {
        List<ProductCard> cards = state.getCards();
        if (state.getSearchId() != renderedSearchId) {
            for (JPanel column : columns) {
                column.removeAll();
            }
            renderedCount = 0;
            renderedSearchId = state.getSearchId();
            scrollPane.getVerticalScrollBar().setValue(0);
        }
        if (cards.size() < renderedCount) {
            throw new IllegalStateException("Browse cards must accumulate across responses");
        }
        for (int index = renderedCount; index < cards.size(); index++) {
            ProductCard product = cards.get(index);
            JPanel cardPanel = createCard(product);
            columns[index % COLUMN_COUNT].add(cardPanel);
            columns[index % COLUMN_COUNT].add(Box.createVerticalStrut(16));
        }
        renderedCount = cards.size();
    }

    private JPanel createCard(ProductCard product) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(225, 225, 225)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        card.setMinimumSize(new Dimension(CARD_WIDTH, 80));
        card.setMaximumSize(new Dimension(CARD_WIDTH, Integer.MAX_VALUE));

        JLabel imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        imageLabel.setVerticalAlignment(JLabel.CENTER);
        fixSize(imageLabel, CARD_IMAGE_WIDTH, CARD_IMAGE_HEIGHT);
        imageLabel.setAlignmentX(LEFT_ALIGNMENT);
        List<String> imageUrls = product.getImageUrls();
        if (imageUrls.isEmpty()) {
            imageLabel.setText("No image");
        } else {
            imageLabel.setText("Loading...");
            loadImage(imageUrls, imageLabel);
        }

        String title = product.getTitle() == null ? "" : product.getTitle();
        JLabel titleLabel = new JLabel("<html><div style='width:210px'>"
                + escapeHtml(shortTitle(title)) + "</div></html>");
        titleLabel.setToolTipText(title);
        fixSize(titleLabel, CARD_IMAGE_WIDTH, CARD_TITLE_HEIGHT);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(imageLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(titleLabel);

        MouseAdapter selectionListener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                onProductSelected.accept(product.getId());
            }

            @Override
            public void mouseEntered(MouseEvent event) {
                card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent event) {
                card.setCursor(Cursor.getDefaultCursor());
            }
        };
        card.addMouseListener(selectionListener);
        imageLabel.addMouseListener(selectionListener);
        titleLabel.addMouseListener(selectionListener);
        return card;
    }

    /** Device pixels per Swing pixel on this view's screen. Call on the EDT. */
    private double displayScale() {
        GraphicsConfiguration configuration = getGraphicsConfiguration();
        // Before the view is on a screen, assume 200% so that images are never blurry.
        return configuration == null ? 2.0 : configuration.getDefaultTransform().getScaleX();
    }

    private void loadImage(List<String> imageUrls, JLabel imageLabel) {
        double displayScale = displayScale();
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
                return new ProductImageIcon(
                        source, CARD_IMAGE_WIDTH, CARD_IMAGE_HEIGHT, displayScale);
            }

            @Override
            protected void done() {
                try {
                    ProductImageIcon image = get();
                    if (image == null) {
                        showImageFailure(imageLabel);
                        return;
                    }
                    imageLabel.setText(null);
                    imageLabel.setIcon(image);
                    checkScrollPosition();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showImageFailure(imageLabel);
                } catch (ExecutionException exception) {
                    showImageFailure(imageLabel);
                }
            }
        }.execute();
    }

    private void showImageFailure(JLabel imageLabel) {
        imageLabel.setIcon(null);
        imageLabel.setText("No image");
        imageLabel.setToolTipText("Image unavailable: all available image URLs failed to load.");
        checkScrollPosition();
    }

    private static void fixSize(JComponent component, int width, int height) {
        Dimension size = new Dimension(width, height);
        component.setMinimumSize(size);
        component.setPreferredSize(size);
        component.setMaximumSize(size);
    }

    private void updateStatus(BrowseState state) {
        if (!state.getError().isEmpty()) {
            statusLabel.setText(state.getError());
            retryButton.setVisible(true);
        } else {
            statusLabel.setText("");
            retryButton.setVisible(false);
        }
        statusPanel.setVisible(!statusLabel.getText().isEmpty());
        noticeLabel.setText(state.getNotice());
        noticeLabel.setVisible(!state.getNotice().isEmpty());
    }

    private void retryLastRequest() {
        if (controller == null || requestInFlight) {
            return;
        }
        setRequestInFlight(true);
        if (lastRequestWasFirst) {
            controller.loadFirstBlock(lastBlockSize, appliedFilters);
        } else {
            controller.loadNextBlock(lastBlockSize);
        }
    }

    private void requestNextBlock() {
        if (controller == null || requestInFlight) {
            return;
        }
        setRequestInFlight(true);
        lastRequestWasFirst = false;
        lastBlockSize = BLOCK_SIZE;
        controller.loadNextBlock(BLOCK_SIZE);
    }

    private void setRequestInFlight(boolean inFlight) {
        requestInFlight = inFlight;
        filterPanel.setApplyEnabled(!inFlight);
    }

    private void checkScrollPosition() {
        BrowseState state = viewModel.getState();
        if (controller == null || requestInFlight || !state.hasMore()
                || !state.isLoadedOnce() || !state.getError().isEmpty()) {
            return;
        }
        javax.swing.BoundedRangeModel model = scrollPane.getVerticalScrollBar().getModel();
        if (isNearEnd(model.getValue(), model.getExtent(), model.getMaximum())) {
            requestNextBlock();
        }
    }

    /**
     * Whether the view is close enough to the end of the content to load more. The arguments
     * are the vertical scrollbar's position, visible height and content height, in pixels.
     */
    static boolean isNearEnd(int value, int extent, int maximum) {
        return maximum - value - extent <= extent * LOAD_AHEAD_SCREENS;
    }

    private static String shortTitle(String title) {
        if (title.length() <= 72) {
            return title;
        }
        return title.substring(0, 69) + "...";
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
