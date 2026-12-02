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
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.event.ChangeListener;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics2D;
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

    private final BrowseViewModel viewModel;
    private final JScrollPane scrollPane;
    private final JPanel[] columns;
    private final JPanel statusPanel;
    private final JLabel statusLabel;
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
            columns[index].setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));
            columnsPanel.add(columns[index]);
        }

        JPanel gridTop = new JPanel(new BorderLayout());
        gridTop.add(columnsPanel, BorderLayout.NORTH);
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
            setRequestInFlight(false);
            BrowseState state = viewModel.getState();
            appendNewCards(state);
            updateStatus(state);
            revalidate();
            repaint();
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
        imageLabel.setPreferredSize(new Dimension(CARD_IMAGE_WIDTH, 280));
        imageLabel.setMinimumSize(new Dimension(CARD_IMAGE_WIDTH, 80));
        imageLabel.setMaximumSize(new Dimension(CARD_IMAGE_WIDTH, 700));
        imageLabel.setAlignmentX(CENTER_ALIGNMENT);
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
        titleLabel.setPreferredSize(new Dimension(CARD_IMAGE_WIDTH, 48));
        titleLabel.setMaximumSize(new Dimension(CARD_IMAGE_WIDTH, 56));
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

    private void loadImage(List<String> imageUrls, JLabel imageLabel) {
        new SwingWorker<BufferedImage, Void>() {
            @Override
            protected BufferedImage doInBackground() throws IOException {
                IOException lastFailure = null;
                for (String imageUrl : imageUrls) {
                    try {
                        BufferedImage image = downloadAndScale(imageUrl);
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

            private BufferedImage downloadAndScale(String imageUrl) throws IOException {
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
                double scale = Math.min(1.0, CARD_IMAGE_WIDTH / (double) source.getWidth());
                int width = Math.max(1, (int) Math.round(source.getWidth() * scale));
                int height = Math.max(1, (int) Math.round(source.getHeight() * scale));
                BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics = scaled.createGraphics();
                try {
                    graphics.drawImage(source, 0, 0, width, height, null);
                } finally {
                    graphics.dispose();
                }
                return scaled;
            }

            @Override
            protected void done() {
                try {
                    BufferedImage image = get();
                    if (image == null) {
                        showImageFailure(imageLabel);
                        return;
                    }
                    imageLabel.setText(null);
                    imageLabel.setIcon(new ImageIcon(image));
                    imageLabel.setPreferredSize(new Dimension(CARD_IMAGE_WIDTH, image.getHeight()));
                    imageLabel.setMinimumSize(new Dimension(CARD_IMAGE_WIDTH, image.getHeight()));
                    imageLabel.setMaximumSize(new Dimension(CARD_IMAGE_WIDTH, image.getHeight()));
                    revalidate();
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
        imageLabel.setPreferredSize(new Dimension(CARD_IMAGE_WIDTH, 280));
        imageLabel.setMinimumSize(new Dimension(CARD_IMAGE_WIDTH, 80));
        imageLabel.setMaximumSize(new Dimension(CARD_IMAGE_WIDTH, 700));
        revalidate();
        checkScrollPosition();
    }

    private void updateStatus(BrowseState state) {
        if (!state.getError().isEmpty()) {
            statusLabel.setText(state.getError());
            retryButton.setVisible(true);
        } else if (state.isLoadedOnce() && state.isEmpty()) {
            statusLabel.setText("No products found");
            retryButton.setVisible(false);
        } else {
            statusLabel.setText("");
            retryButton.setVisible(false);
        }
        statusPanel.setVisible(!statusLabel.getText().isEmpty());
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
        double fraction = (model.getValue() + model.getExtent()) / (double) model.getMaximum();
        boolean contentDoesNotFillViewport = model.getMaximum() <= model.getExtent();
        if (fraction > 0.75 || contentDoesNotFillViewport) {
            requestNextBlock();
        }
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
