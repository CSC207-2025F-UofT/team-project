package view;

import adapters.outfitSelection.OutfitSelectionState;
import adapters.outfitSelection.OutfitSelectionViewModel;
import adapters.outfitSelection.getOutfitSelection.GetOutfitSelectionController;
import adapters.viewProduct.ProductDetailRow;
import adapters.viewProduct.ViewProductController;
import adapters.viewProduct.ViewProductState;
import adapters.viewProduct.ViewProductViewModel;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.font.TextAttribute;
import java.awt.geom.Path2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * A product's page, shown over the page it was opened from (browse or an outfit): a card a
 * little smaller than that page, on a dimmed backdrop that keeps the page visible but blocks
 * clicks and scrolling on it. While open it is the window's glass pane. The X button or Escape
 * closes it; the bookmark button opens the outfit picker for the product, and is filled while
 * the product is in any outfit.
 */
public final class ProductDetailView extends JPanel implements PropertyChangeListener {
    private static final Color SCRIM = new Color(16, 24, 32, 110);
    /** Gap between the edge of the browse page and the card. */
    private static final int PAGE_INSET = 32;
    private static final int CARD_PADDING = 24;
    private static final int COLUMN_GAP = 32;
    private static final int UNDER_IMAGE_HEIGHT = 40;
    private static final int MIN_IMAGE_HEIGHT = 240;
    private static final int MAX_IMAGE_HEIGHT = 640;
    /** Image width over height, as on the browse cards. */
    private static final double IMAGE_ASPECT = 220.0 / 280.0;
    /** The image column takes at most this share of the card's width. */
    private static final double MAX_IMAGE_SHARE = 0.48;

    private final ViewProductViewModel viewModel;
    private final ViewProductController controller;
    private final GetOutfitSelectionController outfitSelectionController;
    private final Consumer<String> onBookmark;
    private final BookmarkIcon bookmarkIcon = new BookmarkIcon();

    private final RoundedPanel card = new RoundedPanel(new BorderLayout(COLUMN_GAP, 0), 18);
    private final JPanel imageHolder = new JPanel(new BorderLayout());
    private final JPanel underImage = new JPanel(new BorderLayout(8, 0));
    private final JLabel shortTitleLabel = new JLabel();
    private final JButton bookmarkButton = Theme.ghost(new JButton(bookmarkIcon));
    private final JButton closeButton = Theme.ghost(new JButton(new CrossIcon()));
    private final WidthTrackingPanel info = new WidthTrackingPanel();
    private final JScrollPane infoScroll = Theme.flatScroll(new JScrollPane(info));

    private JRootPane rootPane;
    private Component previousGlassPane;
    /** The page the card is shown over, placed just inside its bounds. */
    private JComponent page;
    private Runnable onClosed = () -> { };
    private String shownProductId = "";
    private Dimension imageBox = new Dimension(0, 0);

    /**
     * @param viewModel the product page's view model
     * @param controller loads the product shown
     * @param outfitSelectionViewModel tells whether the product is saved, to fill the bookmark
     * @param outfitSelectionController asks whether the product is saved
     * @param onBookmark called with the product ID when the bookmark button is pressed
     */
    public ProductDetailView(ViewProductViewModel viewModel, ViewProductController controller,
                             OutfitSelectionViewModel outfitSelectionViewModel,
                             GetOutfitSelectionController outfitSelectionController,
                             Consumer<String> onBookmark) {
        super(null);
        this.viewModel = viewModel;
        this.controller = controller;
        this.outfitSelectionController = outfitSelectionController;
        this.onBookmark = onBookmark;
        outfitSelectionViewModel.addPropertyChangeListener(this::outfitSelectionChanged);
        setOpaque(false);
        setFocusCycleRoot(true);
        blockEventsToThePageBehind();

        card.setBorder(BorderFactory.createEmptyBorder(
                CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));
        card.add(createImageColumn(), BorderLayout.WEST);
        card.add(createInfoColumn(), BorderLayout.CENTER);
        add(card);

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "closeProduct");
        getActionMap().put("closeProduct", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                close();
            }
        });
        viewModel.addPropertyChangeListener(this);
    }

    /**
     * Shows the page for the given product over another page, and starts loading it. Call on
     * the EDT.
     *
     * @param productId the product to show
     * @param page the page clicked on; the card is placed just inside it, and it stays visible
     *             but blocked behind the card
     * @param onClosed called on the EDT once the card closes, for example to refresh the page
     */
    public void open(String productId, JComponent page, Runnable onClosed) {
        JRootPane root = SwingUtilities.getRootPane(page);
        if (root == null) {
            return;
        }
        this.page = page;
        this.onClosed = onClosed == null ? () -> { } : onClosed;
        if (rootPane == null) {
            rootPane = root;
            previousGlassPane = root.getGlassPane();
            root.setGlassPane(this);
        }
        setVisible(true);
        // Lay out now, so that the image box is sized from the card's real size.
        root.validate();
        shownProductId = productId == null ? "" : productId;
        showLoading();
        closeButton.requestFocusInWindow();
        controller.execute(shownProductId);
        refreshBookmark();
    }

    /** Closes the page and returns to the browse page. Call on the EDT. */
    public void close() {
        if (rootPane == null) {
            return;
        }
        setVisible(false);
        rootPane.setGlassPane(previousGlassPane);
        rootPane = null;
        previousGlassPane = null;
        shownProductId = "";
        page.requestFocusInWindow();
        Runnable closed = onClosed;
        onClosed = () -> { };
        closed.run();
    }

    /** Asks whether the shown product is saved; the answer fills or empties the bookmark. */
    private void refreshBookmark() {
        if (!shownProductId.isEmpty()) {
            outfitSelectionController.execute(shownProductId);
        }
    }

    /**
     * Follows the outfit picker. Loading a product's outfits says whether it is saved, and a
     * finished save may have changed that, so it is asked again.
     */
    private void outfitSelectionChanged(PropertyChangeEvent event) {
        OutfitSelectionState state = (OutfitSelectionState) event.getNewValue();
        // Read now: a save fires this on its own thread, and the state object is reused later.
        boolean loaded = !state.isSaved() && state.getError() == null
                && state.getCreateError() == null && !state.isOutfitCreated();
        boolean saveFinished = state.isSaved();
        String productId = state.getProductID();
        boolean productSaved = state.isProductSaved();
        Runnable update = () -> {
            if (rootPane == null) {
                return;
            }
            if (loaded && shownProductId.equals(productId)) {
                setBookmarkFilled(productSaved);
            } else if (saveFinished) {
                refreshBookmark();
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            update.run();
        } else {
            SwingUtilities.invokeLater(update);
        }
    }

    private void setBookmarkFilled(boolean filled) {
        bookmarkIcon.setFilled(filled);
        bookmarkButton.setToolTipText(filled
                ? ViewProductViewModel.BOOKMARK_SAVED_TOOLTIP
                : ViewProductViewModel.BOOKMARK_TOOLTIP);
        bookmarkButton.repaint();
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        SwingUtilities.invokeLater(() -> {
            if (rootPane == null) {
                return;
            }
            ViewProductState state = viewModel.getState();
            if (!state.getError().isEmpty()) {
                showError(state.getError());
            } else if (state.getProductId().equals(shownProductId)) {
                showProduct(state);
            }
            // Otherwise the result is for a product that is no longer shown.
        });
    }

    @Override
    public void doLayout() {
        Rectangle bounds = new Rectangle(0, 0, getWidth(), getHeight());
        if (page != null && page.isShowing() && page.getParent() != null) {
            bounds = SwingUtilities.convertRectangle(page.getParent(), page.getBounds(), this);
        }
        bounds.grow(-PAGE_INSET, -PAGE_INSET);
        card.setBounds(bounds);
        card.doLayout();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        graphics.setColor(SCRIM);
        graphics.fillRect(0, 0, getWidth(), getHeight());
        super.paintComponent(graphics);
    }

    /** Swallows mouse input outside the card, so the page behind cannot be used or scrolled. */
    private void blockEventsToThePageBehind() {
        MouseAdapter swallow = new MouseAdapter() { };
        addMouseListener(swallow);
        addMouseMotionListener(swallow);
        addMouseWheelListener(swallow);
    }

    private JPanel createImageColumn() {
        imageHolder.setOpaque(false);

        shortTitleLabel.setFont(Theme.font(Font.PLAIN, 13));
        shortTitleLabel.setForeground(Theme.TEXT);
        bookmarkButton.setToolTipText(ViewProductViewModel.BOOKMARK_TOOLTIP);
        bookmarkButton.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        bookmarkButton.addActionListener(event -> {
            if (!shownProductId.isEmpty()) {
                onBookmark.accept(shownProductId);
            }
        });
        underImage.setOpaque(false);
        underImage.add(shortTitleLabel, BorderLayout.CENTER);
        underImage.add(bookmarkButton, BorderLayout.EAST);

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        imageHolder.setAlignmentX(LEFT_ALIGNMENT);
        underImage.setAlignmentX(LEFT_ALIGNMENT);
        column.add(imageHolder);
        column.add(Box.createVerticalStrut(10));
        column.add(underImage);
        return column;
    }

    private JPanel createInfoColumn() {
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(Theme.SURFACE);
        infoScroll.getViewport().setBackground(Theme.SURFACE);

        closeButton.setToolTipText(ViewProductViewModel.CLOSE_TOOLTIP);
        closeButton.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        closeButton.addActionListener(event -> close());
        JPanel closeHolder = new JPanel(new BorderLayout());
        closeHolder.setOpaque(false);
        closeHolder.add(closeButton, BorderLayout.NORTH);

        JPanel column = new JPanel(new BorderLayout(12, 0));
        column.setOpaque(false);
        column.add(infoScroll, BorderLayout.CENTER);
        column.add(closeHolder, BorderLayout.EAST);
        return column;
    }

    private void showLoading() {
        setBookmarkFilled(false);
        imageBox = imageBoxFor(card.getSize());
        setImage(placeholder(ViewProductViewModel.LOADING_TEXT));
        setUnderImage("", false);
        info.removeAll();
        info.add(wrappingText(ViewProductViewModel.LOADING_TEXT, Theme.font(Font.PLAIN, 14),
                Theme.MUTED));
        refresh();
    }

    private void showError(String message) {
        setImage(placeholder("No image"));
        setUnderImage("", false);
        info.removeAll();
        info.add(wrappingText("Something went wrong", Theme.display(22), Theme.TEXT));
        info.add(Box.createVerticalStrut(10));
        info.add(wrappingText(message, Theme.font(Font.PLAIN, 14), Theme.ERROR));
        refresh();
    }

    private void showProduct(ViewProductState state) {
        JLabel imageLabel = placeholder("");
        if (state.getImageUrls().isEmpty()) {
            imageLabel.setText("No image");
        } else {
            imageLabel.setText(ViewProductViewModel.LOADING_TEXT);
            // A new label per product, so a slow image for an earlier product lands nowhere.
            ProductCardPanel.loadImage(state.getImageUrls(), imageLabel, imageBox.width,
                    imageBox.height, ProductCardPanel.displayScale(this),
                    ProductImageIcon.Scaling.FIT, () -> { });
        }
        setImage(imageLabel);
        setUnderImage(state.getTitle(), true);

        info.removeAll();
        info.add(wrappingText(state.getTitle(), Theme.display(24), Theme.TEXT));
        info.add(Box.createVerticalStrut(12));
        info.add(priceRow(state));
        for (ProductDetailRow row : state.getDetails()) {
            info.add(Box.createVerticalStrut(18));
            info.add(leftAligned(Theme.caption(row.getLabel().toUpperCase())));
            info.add(Box.createVerticalStrut(4));
            info.add(wrappingText(row.getValue(), Theme.font(Font.PLAIN, 14), Theme.TEXT));
        }
        if (!state.getColorHexes().isEmpty()) {
            info.add(Box.createVerticalStrut(18));
            info.add(leftAligned(Theme.caption("COLOURS")));
            info.add(Box.createVerticalStrut(6));
            info.add(swatches(state.getColorHexes()));
        }
        if (!state.getDescription().isEmpty()) {
            info.add(Box.createVerticalStrut(18));
            info.add(leftAligned(Theme.caption("DESCRIPTION")));
            info.add(Box.createVerticalStrut(4));
            info.add(wrappingText(state.getDescription(), Theme.font(Font.PLAIN, 14),
                    Theme.TEXT));
        }
        if (!state.getProductUrl().isEmpty()) {
            info.add(Box.createVerticalStrut(18));
            info.add(listingLink(state.getProductLinkText(), state.getProductUrl()));
        }
        refresh();
    }

    private void refresh() {
        infoScroll.getVerticalScrollBar().setValue(0);
        revalidate();
        repaint();
    }

    private void setImage(JLabel imageLabel) {
        fixSize(imageHolder, imageBox.width, imageBox.height);
        imageHolder.removeAll();
        imageHolder.add(imageLabel, BorderLayout.CENTER);
    }

    private void setUnderImage(String title, boolean showBookmark) {
        fixSize(underImage, imageBox.width, UNDER_IMAGE_HEIGHT);
        // JLabel ends the title with "..." when it does not fit beside the bookmark.
        shortTitleLabel.setText(title);
        shortTitleLabel.setToolTipText(title.isEmpty() ? null : title);
        bookmarkButton.setVisible(showBookmark);
    }

    private JLabel placeholder(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(Theme.pastel(shownProductId));
        label.setForeground(Theme.MUTED);
        label.setFont(Theme.font(Font.PLAIN, 13));
        return label;
    }

    /** Fits the image box to the card's height, keeping the browse cards' shape. */
    private static Dimension imageBoxFor(Dimension cardSize) {
        int height = cardSize.height - 2 * CARD_PADDING - UNDER_IMAGE_HEIGHT - 10;
        height = Math.max(MIN_IMAGE_HEIGHT, Math.min(MAX_IMAGE_HEIGHT, height));
        int width = (int) Math.round(height * IMAGE_ASPECT);
        int maxWidth = (int) ((cardSize.width - 2 * CARD_PADDING) * MAX_IMAGE_SHARE);
        if (maxWidth > 0 && width > maxWidth) {
            width = maxWidth;
            height = (int) Math.round(width / IMAGE_ASPECT);
        }
        return new Dimension(width, height);
    }

    private static JPanel priceRow(ViewProductState state) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        JLabel price = new JLabel(state.getPriceText());
        price.setFont(Theme.display(20));
        price.setForeground(Theme.TEXT);
        row.add(price);
        if (!state.getCompareAtPriceText().isEmpty()) {
            JLabel compareAt = new JLabel(state.getCompareAtPriceText());
            Map<TextAttribute, Object> struck = Collections.singletonMap(
                    TextAttribute.STRIKETHROUGH, TextAttribute.STRIKETHROUGH_ON);
            compareAt.setFont(Theme.font(Font.PLAIN, 15).deriveFont(struck));
            compareAt.setForeground(Theme.MUTED);
            row.add(Box.createHorizontalStrut(10));
            row.add(compareAt);
        }
        return leftAligned(row);
    }

    private static JPanel swatches(List<String> hexes) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        for (String hex : hexes) {
            Swatch swatch = new Swatch(new Color(Integer.parseInt(hex, 16)));
            swatch.setToolTipText("#" + hex);
            row.add(swatch);
            row.add(Box.createHorizontalStrut(6));
        }
        return leftAligned(row);
    }

    private JComponent listingLink(String text, String url) {
        JButton link = Theme.link(new JButton(text));
        link.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 8));
        link.setToolTipText(url);
        link.addActionListener(event -> {
            if (!openInBrowser(url)) {
                link.setText("Could not open the browser");
            }
        });
        JPanel holder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        holder.setOpaque(false);
        holder.add(link);
        return leftAligned(holder);
    }

    /** Opens a web link in the user's browser. Returns false if it could not. */
    private static boolean openInBrowser(String url) {
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            if (scheme == null || !(scheme.equalsIgnoreCase("http")
                    || scheme.equalsIgnoreCase("https"))) {
                return false;
            }
            if (!Desktop.isDesktopSupported()
                    || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                return false;
            }
            Desktop.getDesktop().browse(uri);
            return true;
        } catch (URISyntaxException | IOException | RuntimeException exception) {
            return false;
        }
    }

    private static JTextArea wrappingText(String text, Font font, Color color) {
        JTextArea area = new JTextArea(text);
        area.setFont(font);
        area.setForeground(color);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder());
        area.setAlignmentX(LEFT_ALIGNMENT);
        return area;
    }

    private static <T extends JComponent> T leftAligned(T component) {
        component.setAlignmentX(LEFT_ALIGNMENT);
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                component.getPreferredSize().height));
        return component;
    }

    private static void fixSize(JComponent component, int width, int height) {
        Dimension size = new Dimension(width, height);
        component.setMinimumSize(size);
        component.setPreferredSize(size);
        component.setMaximumSize(size);
    }

    /** A panel that is as wide as its scroll pane, so the text in it wraps instead of scrolling. */
    private static final class WidthTrackingPanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation,
                                              int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation,
                                               int direction) {
            return Math.max(16, visibleRect.height - 32);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /** A small round colour sample. */
    private static final class Swatch extends JComponent {
        private static final int SIZE = 22;
        private final Color color;

        private Swatch(Color color) {
            this.color = color;
            setPreferredSize(new Dimension(SIZE, SIZE));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(color);
                g.fillOval(1, 1, SIZE - 3, SIZE - 3);
                g.setColor(Theme.BORDER);
                g.drawOval(1, 1, SIZE - 3, SIZE - 3);
            } finally {
                g.dispose();
            }
        }
    }

    /** Base for the page's line-drawn icons. */
    private abstract static class LineIcon implements Icon {
        private final int width;
        private final int height;

        LineIcon(int width, int height) {
            this.width = width;
            this.height = height;
        }

        @Override
        public final void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(component.isEnabled() ? Theme.TEXT : Theme.MUTED);
                g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND));
                g.translate(x, y);
                draw(g);
            } finally {
                g.dispose();
            }
        }

        abstract void draw(Graphics2D g);

        @Override
        public final int getIconWidth() {
            return width;
        }

        @Override
        public final int getIconHeight() {
            return height;
        }
    }

    /** A bookmark: a tall rectangle with a notch cut into its bottom edge. Filled when saved. */
    private static final class BookmarkIcon extends LineIcon {
        private boolean filled;

        BookmarkIcon() {
            super(18, 22);
        }

        void setFilled(boolean filled) {
            this.filled = filled;
        }

        @Override
        void draw(Graphics2D g) {
            Path2D.Double path = new Path2D.Double();
            path.moveTo(3, 2);
            path.lineTo(15, 2);
            path.lineTo(15, 20);
            path.lineTo(9, 15);
            path.lineTo(3, 20);
            path.closePath();
            if (filled) {
                g.fill(path);
            }
            g.draw(path);
        }
    }

    /** An X for the close button. */
    private static final class CrossIcon extends LineIcon {
        CrossIcon() {
            super(18, 18);
        }

        @Override
        void draw(Graphics2D g) {
            g.drawLine(3, 3, 15, 15);
            g.drawLine(15, 3, 3, 15);
        }
    }
}
