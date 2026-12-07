package view;

import interface_adapter.ManageWatchlist.ManageWatchlistController;
import interface_adapter.DisplayWatchlist.DisplayWatchlistController;
import interface_adapter.DisplayWatchlist.WatchlistState;
import interface_adapter.DisplayWatchlist.DisplayWatchlistViewModel;
import interface_adapter.DisplayWatchlist.WatchlistViewModelListener;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.net.URI;

/**
 * The watchlist page displays every saved movie as a card.
 * It listens to the WatchlistViewModel and redraws itself
 * whenever the watchlist state changes.
 */
public final class WatchlistPageView extends JPanel
        implements WatchlistViewModelListener {

    /** The width of a movie poster. */
    private static final int POSTER_WIDTH = 120;

    /** The height of a movie poster. */
    private static final int POSTER_HEIGHT = 180;

    /** The number of columns in the movie grid. */
    private static final int COLUMNS = 4;

    /** The gap between movie cards. */
    private static final int GRID_GAP = 12;

    /** The gap between page components. */
    private static final int PAGE_GAP = 10;

    /** The padding around the page. */
    private static final int PAGE_PADDING = 16;

    /** The font size of the page title. */
    private static final float TITLE_FONT_SIZE = 22f;

    /** The scrolling increment. */
    private static final int SCROLL_INCREMENT = 16;

    /** The gap between movie card components. */
    private static final int CARD_GAP = 4;

    /** The padding around each movie card. */
    private static final int CARD_PADDING = 4;

    /** The gap between the movie title and remove button. */
    private static final int BOTTOM_GAP = 2;

    /** The red component of the page background. */
    private static final int BACKGROUND_RED = 240;

    /** The green component of the page background. */
    private static final int BACKGROUND_GREEN = 249;

    /** The blue component of the page background. */
    private static final int BACKGROUND_BLUE = 250;

    /** The color component of the poster background. */
    private static final int POSTER_BACKGROUND = 230;

    /** The view model for displaying the watchlist. */
    private final DisplayWatchlistViewModel displayWatchlistViewModel;

    /** The controller for displaying the watchlist. */
    private DisplayWatchlistController displayWatchlistController;

    /** The controller for managing the watchlist. */
    private ManageWatchlistController manageWatchlistController;

    /** The label displaying the page title. */
    private final JLabel titleLabel = new JLabel("My Watchlist");

    /** The label displaying messages to the user. */
    private final JLabel messageLabel = new JLabel(" ");

    /** The panel containing the movie cards. */
    private final JPanel moviesPanel = new JPanel(
            new GridLayout(0, COLUMNS, GRID_GAP, GRID_GAP));

    /**
     * Creates the watchlist page.
     *
     * @param viewModel the display watchlist view model
     */
    public WatchlistPageView(
            final DisplayWatchlistViewModel viewModel) {

        this.displayWatchlistViewModel = viewModel;
        this.displayWatchlistViewModel.addListener(this);

        this.setBackground(new Color(
                BACKGROUND_RED,
                BACKGROUND_GREEN,
                BACKGROUND_BLUE));

        setLayout(new BorderLayout(PAGE_GAP, PAGE_GAP));

        setBorder(BorderFactory.createEmptyBorder(
                PAGE_PADDING,
                PAGE_PADDING,
                PAGE_PADDING,
                PAGE_PADDING));

        // Top: page title and refresh button.
        titleLabel.setFont(titleLabel.getFont().deriveFont(
                Font.BOLD, TITLE_FONT_SIZE));

        final JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(event -> loadWatchlist());

        final JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titleLabel, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Middle: the scrollable grid of movie cards.
        final JPanel gridWrapper =
                new JPanel(new FlowLayout(FlowLayout.LEFT));

        gridWrapper.setOpaque(false);
        moviesPanel.setOpaque(false);
        gridWrapper.add(moviesPanel);

        final JScrollPane scrollPane = new JScrollPane(gridWrapper);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scrollPane.getVerticalScrollBar().setUnitIncrement(
                SCROLL_INCREMENT);

        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom: empty-list or error message.
        messageLabel.setForeground(Color.DARK_GRAY);
        add(messageLabel, BorderLayout.SOUTH);

        render(displayWatchlistViewModel.getState());
    }

    /**
     * Returns the name of the watchlist view.
     *
     * @return the view name
     */
    public String getViewName() {
        return displayWatchlistViewModel.getViewName();
    }

    /**
     * Sets the controller for displaying the watchlist.
     *
     * @param controller the display watchlist controller
     */
    public void setDisplayWatchlistController(
            final DisplayWatchlistController controller) {
        this.displayWatchlistController = controller;
    }

    /**
     * Sets the controller for managing the watchlist.
     *
     * @param controller the manage watchlist controller
     */
    public void setManageWatchlistController(
            final ManageWatchlistController controller) {
        this.manageWatchlistController = controller;
    }

    /**
     * Asks the Display Watchlist use case to reload
     * the current user's watchlist.
     */
    public void loadWatchlist() {
        if (displayWatchlistController != null) {
            displayWatchlistController.execute(
                    displayWatchlistViewModel.getState().getUsername());
        }
    }

    @Override
    public void onWatchlistStateChanged(final WatchlistState state) {
        // Always redraw on the Swing event dispatch thread.
        SwingUtilities.invokeLater(() -> render(state));
    }

    /**
     * Renders the current watchlist state.
     *
     * @param state the current watchlist state
     */
    private void render(final WatchlistState state) {
        final String username = state.getUsername();

        titleLabel.setText(username == null || username.isEmpty()
                ? "My Watchlist" : username + "'s Watchlist");

        moviesPanel.removeAll();

        for (WatchlistState.Item item : state.getItems()) {
            moviesPanel.add(createMovieCard(item));
        }

        if (!state.getErrorMessage().isEmpty()) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText(state.getErrorMessage());
        } else if (state.getItems().isEmpty()) {
            messageLabel.setForeground(Color.DARK_GRAY);
            messageLabel.setText(
                    "Your watchlist is empty. "
                            + "Add a movie from its details page.");
        } else {
            messageLabel.setForeground(Color.DARK_GRAY);
            messageLabel.setText(
                    state.getItems().size()
                            + " movie(s) in your watchlist.");
        }

        moviesPanel.revalidate();
        moviesPanel.repaint();
    }

    /**
     * Creates a card for a movie in the watchlist.
     *
     * @param item the movie to display
     * @return the movie card panel
     */
    private JPanel createMovieCard(final WatchlistState.Item item) {
        final JPanel card = new JPanel(
                new BorderLayout(CARD_GAP, CARD_GAP));

        card.setBorder(BorderFactory.createEmptyBorder(
                CARD_PADDING,
                CARD_PADDING,
                CARD_PADDING,
                CARD_PADDING));

        card.setOpaque(false);

        final JLabel posterLabel =
                new JLabel("Loading...", SwingConstants.CENTER);

        posterLabel.setPreferredSize(
                new Dimension(POSTER_WIDTH, POSTER_HEIGHT));

        posterLabel.setOpaque(true);

        posterLabel.setBackground(new Color(
                POSTER_BACKGROUND,
                POSTER_BACKGROUND,
                POSTER_BACKGROUND));

        loadPoster(item.getPosterUrl(), posterLabel);

        final JLabel nameLabel = new JLabel(
                "<html><div style='width:"
                        + POSTER_WIDTH
                        + "px;text-align:center'>"
                        + escapeHtml(item.getTitle())
                        + "</div></html>",
                SwingConstants.CENTER);

        final JButton removeButton = new JButton("Remove");

        removeButton.addActionListener(event -> {
            if (manageWatchlistController != null) {
                manageWatchlistController.remove(
                        displayWatchlistViewModel.getState().getUsername(),
                        item.getMovieId(),
                        item.getTitle(),
                        item.getPosterUrl());

                loadWatchlist();
            }
        });

        final JPanel bottom = new JPanel(
                new BorderLayout(BOTTOM_GAP, BOTTOM_GAP));

        bottom.setOpaque(false);
        bottom.add(nameLabel, BorderLayout.CENTER);
        bottom.add(removeButton, BorderLayout.SOUTH);

        card.add(posterLabel, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        return card;
    }

    /**
     * Downloads the poster in the background
     * so the page does not freeze.
     *
     * @param posterUrl the URL of the poster
     * @param posterLabel the label displaying the poster
     */
    private void loadPoster(final String posterUrl,
                            final JLabel posterLabel) {

        if (posterUrl == null || posterUrl.isBlank()) {
            posterLabel.setText("No poster");
            return;
        }

        new SwingWorker<ImageIcon, Void>() {

            @Override
            protected ImageIcon doInBackground() throws Exception {
                final BufferedImage image =
                        ImageIO.read(URI.create(posterUrl).toURL());

                if (image == null) {
                    return null;
                }

                return new ImageIcon(image.getScaledInstance(
                        POSTER_WIDTH,
                        POSTER_HEIGHT,
                        Image.SCALE_SMOOTH));
            }

            @Override
            protected void done() {
                try {
                    final ImageIcon icon = get();

                    if (icon == null) {
                        posterLabel.setText("No poster");
                    } else {
                        posterLabel.setText(null);
                        posterLabel.setIcon(icon);
                    }
                } catch (Exception ex) {
                    posterLabel.setText("No poster");
                }
            }
        }.execute();
    }

    /**
     * Escapes special HTML characters in the given text.
     *
     * @param text the original text
     * @return the escaped text
     */
    private static String escapeHtml(final String text) {
        if (text == null) {
            return "";
        }

        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
