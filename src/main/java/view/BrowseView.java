package view;

import adapters.browse.BrowseController;
import adapters.browse.BrowseState;
import adapters.browse.BrowseViewModel;
import adapters.browse.FilterForm;
import adapters.browse.ProductCard;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.function.Consumer;

/** The browse page: a scrolling grid of product cards with the search bar and filters. */
public final class BrowseView extends JPanel implements PropertyChangeListener {
    public static final int BLOCK_SIZE = 20;
    /** More products load when this many screen heights, or fewer, are left below the view. */
    private static final double LOAD_AHEAD_SCREENS = 1.5;

    private final BrowseViewModel viewModel;
    private final JScrollPane scrollPane;
    private final JPanel grid;
    private final JPanel statusPanel;
    private final JLabel statusLabel;
    private final JLabel noticeLabel;
    private final JButton retryButton;
    private final FilterPanel filterPanel = new FilterPanel(this::applyFilters);
    private final FadingHeader header;
    private final JPanel gridTop;
    // The space kept above the results for the search bar, and the last scroll position.
    private int headerSpace = -1;
    private int lastScrollValue;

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
        // Laid out in doLayout: the search bar floats over the top of the scrolling results.
        super(null);
        this.viewModel = viewModel;

        grid = ProductCardPanel.createGrid();
        grid.setBorder(BorderFactory.createEmptyBorder(20, 0, 30, 0));

        gridTop = new JPanel(new BorderLayout());
        gridTop.add(grid, BorderLayout.NORTH);
        // Shown after the cards, where the user is when the results run out.
        noticeLabel = new JLabel("", JLabel.CENTER);
        noticeLabel.setVerticalAlignment(JLabel.TOP);
        Theme.caption(noticeLabel);
        noticeLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 24, 8));
        gridTop.add(noticeLabel, BorderLayout.CENTER);
        scrollPane = Theme.flatScroll(new JScrollPane(gridTop));
        // The results show through the faded search bar, so the viewport must repaint rather
        // than copy pixels on screen when it scrolls, or it would copy the bar along with them.
        scrollPane.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        ChangeListener scrollListener = event -> {
            fadeHeaderIfScrolledDown();
            checkScrollPosition();
        };
        scrollPane.getVerticalScrollBar().getModel().addChangeListener(scrollListener);
        // The bar stops short of the scrollbar, so it moves when the scrollbar comes and goes.
        scrollPane.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                revalidate();
            }
        });

        statusPanel = new JPanel();
        statusPanel.setLayout(new BoxLayout(statusPanel, BoxLayout.X_AXIS));
        statusPanel.setBackground(Theme.ERROR_FILL);
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        statusLabel = new JLabel();
        statusLabel.setForeground(Theme.ERROR);
        retryButton = Theme.secondaryButton("Retry");
        retryButton.addActionListener(event -> retryLastRequest());
        statusPanel.add(statusLabel);
        statusPanel.add(Box.createHorizontalStrut(8));
        statusPanel.add(retryButton);

        header = new FadingHeader(new BorderLayout(), Theme.SURFACE, scrollPane);
        header.add(filterPanel, BorderLayout.NORTH);
        header.add(statusPanel, BorderLayout.SOUTH);
        // Added first, so it is painted over the results.
        add(header);
        add(scrollPane);
        updateStatus(viewModel.getState());
        viewModel.addPropertyChangeListener(this);
    }

    /**
     * Places the results across the whole view and the search bar over their top. The results
     * start below the bar, so it covers nothing until the user scrolls.
     */
    @Override
    public void doLayout() {
        scrollPane.setBounds(0, 0, getWidth(), getHeight());
        scrollPane.doLayout();
        JViewport viewport = scrollPane.getViewport();
        int headerHeight = header.getPreferredSize().height;
        header.setBounds(0, 0, viewport.getX() + viewport.getWidth(), headerHeight);
        if (headerHeight != headerSpace) {
            headerSpace = headerHeight;
            gridTop.setBorder(BorderFactory.createEmptyBorder(headerHeight, 0, 0, 0));
        }
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension results = scrollPane.getPreferredSize();
        Dimension bar = header.getPreferredSize();
        return new Dimension(Math.max(results.width, bar.width), results.height);
    }

    /** The search bar overlaps the results, so Swing must paint the bar after them. */
    @Override
    public boolean isOptimizedDrawingEnabled() {
        return false;
    }

    /** Fades the search bar when the results move down, never when they move up. */
    private void fadeHeaderIfScrolledDown() {
        int value = scrollPane.getVerticalScrollBar().getValue();
        if (value > lastScrollValue) {
            header.fade();
        }
        lastScrollValue = value;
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

    /**
     * Clears the search box and every filter, and shows the unfiltered products from the top,
     * as when the user first arrives. A search still running finishes first and is replaced.
     */
    public void resetSearch() {
        filterPanel.clear();
        appliedFilters = FilterForm.empty();
        header.makeSolid();
        scrollPane.getVerticalScrollBar().setValue(0);
        loadInitialBlock();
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
            grid.removeAll();
            renderedCount = 0;
            renderedSearchId = state.getSearchId();
            scrollPane.getVerticalScrollBar().setValue(0);
        }
        if (cards.size() < renderedCount) {
            throw new IllegalStateException("Browse cards must accumulate across responses");
        }
        for (int index = renderedCount; index < cards.size(); index++) {
            ProductCard product = cards.get(index);
            grid.add(createCard(product));
        }
        renderedCount = cards.size();
    }

    private JPanel createCard(ProductCard product) {
        // Looked up on click, so a later setOnProductSelected also applies to existing cards.
        return ProductCardPanel.create(product, ProductCardPanel.displayScale(this),
                productId -> onProductSelected.accept(productId), this::checkScrollPosition);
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
}
