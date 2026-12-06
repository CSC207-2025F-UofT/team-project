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
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeListener;
import java.awt.BorderLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.function.Consumer;

public final class BrowseView extends JPanel implements PropertyChangeListener {
    public static final int BLOCK_SIZE = 20;
    private static final int COLUMN_COUNT = 4;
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
            columns[index].setBorder(BorderFactory.createEmptyBorder(20, 8, 12, 8));
            columnsPanel.add(columns[index]);
        }

        JPanel gridTop = new JPanel(new BorderLayout());
        gridTop.add(columnsPanel, BorderLayout.NORTH);
        // Shown after the cards, where the user is when the results run out.
        noticeLabel = new JLabel("", JLabel.CENTER);
        noticeLabel.setVerticalAlignment(JLabel.TOP);
        Theme.caption(noticeLabel);
        noticeLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 24, 8));
        gridTop.add(noticeLabel, BorderLayout.CENTER);
        scrollPane = Theme.flatScroll(new JScrollPane(gridTop));
        ChangeListener scrollListener = event -> checkScrollPosition();
        scrollPane.getVerticalScrollBar().getModel().addChangeListener(scrollListener);
        add(scrollPane, BorderLayout.CENTER);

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
            columns[index % COLUMN_COUNT].add(Box.createVerticalStrut(18));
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
