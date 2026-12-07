package view;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.IntFunction;

/** A card listing the logged-in user's saved movies. */
public final class FavoritesPageView extends JPanel {
    public static final class MovieInfo {
        /** Title displayed for the movie. */
        private final String title;
        /** URL of the individual movie poster. */
        private final String posterUrl;

        /**
         * Creates the metadata shown on one gallery card.
         * @param movieTitle movie name
         * @param imageUrl individual poster URL
         */
        public MovieInfo(final String movieTitle, final String imageUrl) {
            this.title = movieTitle;
            this.posterUrl = imageUrl;
        }
    }

    /** Holds the title and decoded poster for one gallery card. */
    private static final class Row {
        /** TMDB identifier for this card. */
        private final int id;
        /** Title displayed for the movie. */
        private final String title;
        /** Poster displayed on the movie card. */
        private final BufferedImage poster;

        Row(final int selectedId, final MovieInfo movie) {
            this.id = selectedId;
            title = movie == null || movie.title == null
                            || movie.title.isBlank()
                    ? "TMDB movie #" + selectedId
                    : movie.title;
            poster = movie == null ? null : loadPoster(movie.posterUrl);
        }
    }

    /** Gallery background color. */
    private static final Color PAPER = new Color(245, 247, 244);
    /** Gallery text color. */
    private static final Color INK = new Color(30, 54, 54);
    /** Card and header border color. */
    private static final Color LINE = new Color(208, 219, 215);
    /** Spacing between adjacent cards in pixels. */
    private static final int GAP = 16;

    /** Background behind a missing poster. */
    private static final Color POSTER_BACKGROUND = new Color(230, 236, 232);
    /** Card padding. */
    private static final int CARD_PADDING = 8;
    /** Card bottom padding. */
    private static final int CARD_BOTTOM_PADDING = 10;
    /** Title size. */
    private static final int TITLE_SIZE = 15;
    /** Min card width. */
    private static final int MIN_CARD_WIDTH = 190;
    /** Max card width. */
    private static final int MAX_CARD_WIDTH = 232;
    /** Page top. */
    private static final int PAGE_TOP = 20;
    /** Page side. */
    private static final int PAGE_SIDE = 22;
    /** Page bottom. */
    private static final int PAGE_BOTTOM = 16;
    /** Header gap. */
    private static final int HEADER_GAP = 12;
    /** Heading size. */
    private static final int HEADING_SIZE = 30;
    /** Scroll increment. */
    private static final int SCROLL_INCREMENT = 24;
    /** Connect timeout ms. */
    private static final int CONNECT_TIMEOUT_MS = 3000;
    /** Read timeout ms. */
    private static final int READ_TIMEOUT_MS = 5000;
    /** Poster height ratio. */
    private static final int POSTER_HEIGHT_RATIO = 3;

    /** Displays one portrait poster and the associated movie title. */
    private static final class MovieCard extends JPanel {
        /** Poster displayed on the movie card. */
        private final JLabel poster;
        /** Title displayed for the movie. */
        private final JTextArea title;

        MovieCard(final Row movie) {
            super(new BorderLayout(0, CARD_PADDING));
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(LINE),
                    BorderFactory.createEmptyBorder(CARD_PADDING, CARD_PADDING,
                            CARD_BOTTOM_PADDING, CARD_PADDING)));
            poster = new JLabel(movie.poster == null ? "No poster" : "",
                    SwingConstants.CENTER) {
                @Override
                protected void paintComponent(final Graphics graphics) {
                    super.paintComponent(graphics);
                    if (movie.poster != null) {
                        // Fill a portrait frame, trimming only the excess on
                        // the longer axis.
                        Graphics2D g = (Graphics2D) graphics.create();
                        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                        double scale = Math.max(
                                (double) getWidth() / movie.poster.getWidth(),
                                (double) getHeight()
                                        / movie.poster.getHeight());
                        int w = (int) Math.ceil(
                                movie.poster.getWidth() * scale);
                        int h = (int) Math.ceil(
                                movie.poster.getHeight() * scale);
                        g.drawImage(movie.poster, (getWidth() - w) / 2,
                                (getHeight() - h) / 2, w, h, null);
                        g.dispose();
                    }
                }
            };
            poster.setOpaque(true);
            poster.setBackground(POSTER_BACKGROUND);
            poster.setForeground(INK);
            add(poster, BorderLayout.NORTH);
            title = new JTextArea(movie.title);
            title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, TITLE_SIZE));
            title.setForeground(INK);
            title.setOpaque(false);
            title.setEditable(false);
            title.setFocusable(false);
            title.setLineWrap(true);
            title.setWrapStyleWord(true);
            add(title, BorderLayout.CENTER);
        }

        int measureHeight(final int width) {
            Insets edges = getInsets();
            int inside = Math.max(1, width - edges.left - edges.right);
            int posterHeight = (inside * POSTER_HEIGHT_RATIO + 1) / 2;
            if (poster.getPreferredSize().height != posterHeight) {
                poster.setPreferredSize(new Dimension(inside, posterHeight));
            }
            title.setSize(inside, Short.MAX_VALUE);
            return getPreferredSize().height;
        }
    }

    /** Lays out visible movie cards in a responsive grid. */
    private final JPanel rows = new JPanel(null) {
        private int arrange(final boolean apply) {
            int available = Math.max(1, getWidth());
            int columns =
                    Math.max(1, (available + GAP) / (MIN_CARD_WIDTH + GAP));
            int width = Math.min(MAX_CARD_WIDTH,
                    (available - (columns - 1) * GAP) / columns);
            int top = 0;
            for (int start = 0; start < getComponentCount(); start += columns) {
                int end = Math.min(start + columns, getComponentCount());
                int height = 0;
                for (int i = start; i < end; i++) {
                    height = Math.max(height,
                            ((MovieCard) getComponent(i)).measureHeight(width));
                }
                if (apply) {
                    for (int i = start; i < end; i++) {
                        getComponent(i).setBounds((i - start) * (width + GAP),
                                top, width, height);
                    }
                }
                top += height + GAP;
            }
            return Math.max(0, top - GAP);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(1, arrange(false));
        }

        @Override
        public void doLayout() {
            arrange(true);
        }
    };
    /** Shows loading progress, errors, or the number of displayed movies. */
    private final JLabel status = new JLabel();
    /** Loads the saved IDs for one account. */
    private final Function<String, List<Integer>> loadIds;
    /** Looks up gallery metadata by movie ID. */
    private final IntFunction<MovieInfo> loadMovie;
    /** Removes one favorite and supplies its restore action. */
    private final BiFunction<String, Integer, Optional<BooleanSupplier>>
            removeMovie;
    /** Restores the latest removed movie. */
    private final JButton undo = new JButton("Undo");
    /** Restore action for the current visit. */
    private BooleanSupplier pendingUndo;
    /** Active gallery load, cancelled when the page closes or reopens. */
    private SwingWorker<Void, Row> worker;
    /** Returns to the page from which this gallery was opened. */
    private Runnable goBack;
    /** Account whose favorites are displayed. */
    private String activeUsername;

    /**
     * Creates the gallery using account-scoped actions supplied by the app
     * builder.
     * @param idLoader reads saved IDs in display order
     * @param movieLoader resolves movie metadata for one ID
     * @param removeAction removes one movie and returns an opaque restore
     *         action
     */
    public FavoritesPageView(final Function<String, List<Integer>> idLoader,
            final IntFunction<MovieInfo> movieLoader,
            final BiFunction<String, Integer, Optional<BooleanSupplier>>
                    removeAction) {
        super(new BorderLayout(CARD_PADDING, CARD_PADDING));
        this.loadIds = idLoader;
        this.loadMovie = movieLoader;
        this.removeMovie = removeAction;
        setBackground(PAPER);
        setBorder(BorderFactory.createEmptyBorder(
                PAGE_TOP, PAGE_SIDE, PAGE_BOTTOM, PAGE_SIDE));
        JPanel header = new JPanel(new BorderLayout(HEADER_GAP, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LINE),
                BorderFactory.createEmptyBorder(0, 0, HEADER_GAP, 0)));
        JLabel heading = new JLabel("My Favorites");
        heading.setFont(new Font(Font.SERIF, Font.BOLD, HEADING_SIZE));
        heading.setForeground(INK);
        JButton back = new JButton("Back");
        back.addActionListener(event -> {
            cancelLoad();
            clearUndo();
            goBack.run();
        });
        header.add(heading, BorderLayout.WEST);
        header.add(back, BorderLayout.EAST);
        rows.setBackground(PAPER);
        JScrollPane scroll =
                new JScrollPane(rows, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                        JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(PAPER);
        scroll.getVerticalScrollBar().setUnitIncrement(SCROLL_INCREMENT);
        rows.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(
                    final java.awt.event.ComponentEvent event) {
                rows.revalidate();
            }
        });
        status.setForeground(INK);
        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout(CARD_PADDING, 0));
        footer.setOpaque(false);
        undo.setToolTipText("Undo the last removal");
        undo.setEnabled(false);
        undo.addActionListener(event -> undoRemoval());
        footer.add(status, BorderLayout.CENTER);
        footer.add(undo, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
    }

    /**
     * Cancels any previous load and refreshes the gallery for this account.
     *
     * @param username account that owns the favorites
     * @param backAction action that returns to the previous page
     */
    public void open(final String username, final Runnable backAction) {
        cancelLoad();
        clearUndo();
        activeUsername = username;
        this.goBack = backAction;
        rows.removeAll();
        rows.revalidate();
        rows.repaint();
        if (username == null || username.isBlank()) {
            status.setText("Please sign in to view your favorites.");
            return;
        }
        status.setText("Loading favorites...");
        worker = new SwingWorker<Void, Row>() {
            @Override
            protected Void doInBackground() {
                for (int id : loadIds.apply(username)) {
                    if (isCancelled()) {
                        break;
                    }
                    publish(new Row(id, loadMovie.apply(id)));
                }
                return null;
            }

            @Override
            protected void process(final List<Row> batch) {
                if (worker == this && !isCancelled()) {
                    for (Row row : batch) {
                        addRow(username, row);
                    }
                    rows.revalidate();
                    rows.repaint();
                }
            }

            @Override
            protected void done() {
                if (worker != this || isCancelled()) {
                    return;
                }
                try {
                    get();
                    showCount();
                } catch (ExecutionException e) {
                    status.setText(
                            "Could not load favorites. Please try again.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        };
        worker.execute();
    }

    /**
     * Downloads the image for a card, returning null when it is unavailable.
     * @return decoded poster, or null if unavailable
     * @param address poster URL
     */
    private static BufferedImage loadPoster(final String address) {
        if (address == null || address.isBlank() || address.endsWith("/w500")) {
            return null;
        }
        try {
            URLConnection connection = new URL(address).openConnection();
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            try (InputStream input = connection.getInputStream()) {
                return ImageIO.read(input);
            }
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Adds a card whose Remove button acts on the supplied account and movie.
     * @param username owner of the favorites
     * @param movie movie to display
     */
    private void addRow(final String username, final Row movie) {
        MovieCard row = new MovieCard(movie);
        JButton remove = new JButton("Remove");
        remove.getAccessibleContext().setAccessibleName(
                "Remove " + movie.title + " from favorites");
        remove.addActionListener(event -> {
            try {
                Optional<BooleanSupplier> restore =
                        removeMovie.apply(username, movie.id);
                if (restore.isEmpty()) {
                    open(username, goBack);
                    return;
                }
                pendingUndo = restore.get();
                undo.setEnabled(true);
                rows.remove(row);
                rows.revalidate();
                rows.repaint();
                showCount();
            } catch (RuntimeException e) {
                status.setText(
                        "Could not remove this favorite. Please try again.");
            }
        });
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        actions.setOpaque(false);
        actions.add(remove);
        row.add(actions, BorderLayout.SOUTH);
        rows.add(row);
    }

    /**
     * Restores the last removed entry and reloads the saved order and posters.
     */
    private void undoRemoval() {
        if (pendingUndo == null) {
            return;
        }
        try {
            pendingUndo.getAsBoolean();
            open(activeUsername, goBack);
        } catch (RuntimeException error) {
            status.setText(
                    "Could not restore this favorite. Please try Undo again.");
        }
    }

    /** Discards the previous page visit's restore action. */
    private void clearUndo() {
        pendingUndo = null;
        undo.setEnabled(false);
    }

    /** Updates the status label after cards have been added or removed. */
    private void showCount() {
        int count = rows.getComponentCount();
        status.setText(count == 0
                        ? "You have no favorites yet."
                        : count + (count == 1 ? " movie" : " movies"));
    }

    /**
     * Cancels the current refresh and ignores any remaining results from it.
     */
    private void cancelLoad() {
        if (worker != null) {
            worker.cancel(true);
            worker = null;
        }
    }
}
