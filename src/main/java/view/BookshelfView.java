package view;

import interface_adapter.search.SearchController;
import interface_adapter.sort_bookshelf.SortBookshelfController;
import interface_adapter.sort_bookshelf.SortBookshelfState;
import interface_adapter.sort_bookshelf.SortBookshelfViewModel;
import interface_adapter.sort_bookshelf.SortBookshelfViewModelListener;
import interface_adapter.ViewManagerModel;
import interface_adapter.search.SearchViewModel;
import use_case.sort_bookshelf.SortOption;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Swing view of the user's bookshelf with a title, a search box,
 * a shelf showing a page of book covers with left and right arrows, and a dropdown
 * for choosing how the shelf is sorted.
 * The artwork is a bundled background image; every component is placed at a fraction of the
 * window size so it stays lined up with the artwork when the window is resized.
 */
public class BookshelfView extends JPanel implements SortBookshelfViewModelListener {
    private static final int BOOKS_PER_PAGE = 7;

    private static final String BACKGROUND_PATH = "/images/bookshelf-background.png";
    private static final String FONT_PATH = "/fonts/PressStart2P-Regular.ttf";

    // Where each component sits, as {x, y, width, height} fractions of the window.
    // fraction = pixel position / artwork size.
    private static final double[] TITLE_AREA = {0.00, 0.10, 1.00, 0.24};
    private static final double[] SEARCH_AREA = {0.03, 0.43, 0.94, 0.08};
    private static final double[] SLOTS_AREA = {0.11, 0.60, 0.78, 0.23};
    private static final double[] SORT_AREA = {0.50, 0.90, 0.47, 0.07};
    private static final double[] STATUS_AREA = {0.03, 0.90, 0.45, 0.07};
    private static final double[] FALLBACK_SHELF_AREA = {0.03, 0.55, 0.94, 0.33};
    private static final double LEFT_ARROW_CENTER_X = 0.07;
    private static final double RIGHT_ARROW_CENTER_X = 0.93;
    private static final double ARROW_CENTER_Y = 0.715;
    private static final int ARROW_SIZE = 36;
    private static final Dimension DEFAULT_SIZE = new Dimension(760, 520);
    private static final int MAX_PREFERRED_WIDTH = 900;

    // Set colours.
    private static final Color BACKGROUND_TOP = new Color(0xFDEFC9);
    private static final Color BACKGROUND_BOTTOM = new Color(0xF9C7A0);
    private static final Color TITLE_BROWN = new Color(0x7A4A48);
    private static final Color LABEL_GOLD = new Color(0xD9953A);
    private static final Color FIELD_TAN = new Color(0xF7DDB0);
    private static final Color SHELF_BROWN = new Color(0x5E3C3F);
    private static final Color SLOT_PINK = new Color(0xFBE3E3);
    private static final Color ARROW_FILL = new Color(0xFCE9C2);

    // Pixel font sizes.
    private static final Font TITLE_FONT = loadPixelFont(32f);
    private static final Font LABEL_FONT = loadPixelFont(12f);
    private static final Font SMALL_FONT = loadPixelFont(8f);

    private final SortBookshelfViewModel viewModel;
    private final ViewManagerModel viewManagerModel;
    //private SortBookshelfController sortController;
    private SearchController searchController;
    private Consumer<String> onBookSelected;
    private Consumer<String> onSearch;

    private final BufferedImage backgroundImage = loadBackground();

    // The books on the shelf, in display order. Each book sits at the same index in every list.
    private List<String> openLibraryIds = new ArrayList<>();
    private List<String> titles = new ArrayList<>();
    private List<String> authors = new ArrayList<>();
    private List<Integer> coverIds = new ArrayList<>();
    private List<Integer> ratings = new ArrayList<>();
    private int pageIndex;

    private final JLabel titleLabel = new JLabel("My Bookshelf", SwingConstants.CENTER);
    private final JTextField searchField = new HintField("insert book name");
    private final JPanel searchBox = new JPanel(new BorderLayout());
    private final JComboBox<SortOption> sortBox = new JComboBox<>(SortOption.values());
    private final JPanel sortPanel = new JPanel(new BorderLayout());
    private final JPanel slotsPanel = new JPanel(new GridLayout(1, BOOKS_PER_PAGE, 10, 0));
    private final ArrowButton previousButton = new ArrowButton(true);
    private final ArrowButton nextButton = new ArrowButton(false);
    private final JLabel statusLabel = new JLabel(" ");
    private SortBookshelfController sortController;

    public BookshelfView(SortBookshelfViewModel viewModel, ViewManagerModel viewManagerModel) {
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
        this.viewModel.addListener(this);

        setLayout(null);   // components are placed by fractions in doLayout()
        buildComponents();
        add(titleLabel);
        add(searchBox);
        add(previousButton);
        add(slotsPanel);
        add(nextButton);
        add(sortPanel);
        add(statusLabel);

        // Arrows: flip between pages of books
        previousButton.addActionListener(evt -> goToPage(pageIndex - 1));
        nextButton.addActionListener(evt -> goToPage(pageIndex + 1));

        // Dropdown: show readable names, and run the chosen sort from the first page
        sortBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean selected, boolean focus) {
                final JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, describe((SortOption) value), index, selected, focus);
                label.setFont(SMALL_FONT);
                return label;
            }
        });
        sortBox.addActionListener(evt -> {
            if (evt.getSource().equals(sortBox)) {
                pageIndex = 0;
                refresh();
            }
        });

//        // TEMP: fake book so there's something to click
//        openLibraryIds.add("OL45804W");
//        titles.add("Fantastic Mr Fox");
//        authors.add("Roald Dahl");
//        coverIds.add(8739161);
//        ratings.add(5);

        showPage();  // empty slots and dimmed arrows until the first state arrives
    }

    /**
     * Sets the controller that runs the sort.
     * @param controller the sort bookshelf controller
     */
    public void setSortController(SortBookshelfController controller) {
        this.sortController = controller;
    }

    /**
     * Sets what happens when the user clicks a book.
     * @param onBookSelected receives the clicked book's Open Library ID
     */
    public void setOnBookSelected(Consumer<String> onBookSelected) {
        this.onBookSelected = onBookSelected;
    }

    /**
     * Sets what happens when the user presses Enter in the search box.
     * @param onSearch receives the text that was typed
     */
    public void setOnSearch(Consumer<String> onSearch) {
        this.onSearch = onSearch;
    }

    /**
     * Re-runs the sort that is currently selected.
     * Call once after the view is wired up, and again after a book is added,
     * removed or reviewed, so the list is never out of date.
     */
    public void refresh() {
        if (sortController != null) {
            sortController.execute((SortOption) sortBox.getSelectedItem());
        }
    }

    // VIEW MODEL LISTENER

    /** Called by the view model whenever its state changes: redraw everything from the state. */
    @Override
    public void stateChanged() {
        final SortBookshelfState state = viewModel.getState();
        openLibraryIds = new ArrayList<>(state.getOpenLibraryIds());
        titles = new ArrayList<>(state.getTitles());
        authors = new ArrayList<>(state.getAuthors());
        coverIds = new ArrayList<>(state.getCoverIds());
        ratings = new ArrayList<>(state.getRatings());

        pageIndex = Math.min(pageIndex, lastPage());
        showPage();

        if (state.getError() != null) {
            statusLabel.setText(state.getError());
        } else {
            statusLabel.setText(bookCount() == 0 ? "Your bookshelf is empty." : " ");
        }
    }

    // PAGING

    /** The number of books to show; the smallest list size, so a mismatch can never go out of range. */
    private int bookCount() {
        return Math.min(Math.min(openLibraryIds.size(), titles.size()),
                Math.min(authors.size(), Math.min(coverIds.size(), ratings.size())));
    }

    private int lastPage() {
        return Math.max(0, (bookCount() - 1) / BOOKS_PER_PAGE);
    }

    private void goToPage(int page) {
        pageIndex = Math.max(0, Math.min(page, lastPage()));
        showPage();
    }

    private void showPage() {
        slotsPanel.removeAll();
        final int start = pageIndex * BOOKS_PER_PAGE;
        for (int i = start; i < start + BOOKS_PER_PAGE; i++) {
            if (i < bookCount()) {
                slotsPanel.add(new BookSlot(openLibraryIds.get(i), titles.get(i),
                        authors.get(i), coverIds.get(i), ratings.get(i)));
            } else {
                final JPanel empty = new JPanel();
                empty.setOpaque(false);
                slotsPanel.add(empty);
            }
        }
        previousButton.setEnabled(pageIndex > 0);
        nextButton.setEnabled(pageIndex < lastPage());
        slotsPanel.revalidate();
        slotsPanel.repaint();
    }

    // LAYOUT AND BACKGROUND

    private void buildComponents() {
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(TITLE_BROWN);

        // The search box is just a button that opens the search view.
        final JLabel searchLabel = new JLabel("Search Book", SwingConstants.CENTER);
        searchLabel.setFont(LABEL_FONT);
        searchLabel.setForeground(LABEL_GOLD);

        searchBox.setBackground(FIELD_TAN);
        searchBox.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        searchBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        searchBox.add(searchLabel, BorderLayout.CENTER);   // CENTER, so the text is centered

        final MouseAdapter openSearch = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                viewManagerModel.setState(SearchViewModel.VIEW_NAME);
                viewManagerModel.notifyViewChanged();
            }
        };
        searchBox.addMouseListener(openSearch);
        searchLabel.addMouseListener(openSearch);   // the label sits on top, so it needs the listener too

        final JLabel sortLabel = new JLabel(" Sort Shelf ");
        sortLabel.setFont(LABEL_FONT);
        sortLabel.setForeground(LABEL_GOLD);
        sortBox.setBackground(FIELD_TAN);
        sortBox.setForeground(TITLE_BROWN);
        sortPanel.setBackground(Color.WHITE);
        sortPanel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        sortPanel.add(sortLabel, BorderLayout.WEST);
        sortPanel.add(sortBox, BorderLayout.CENTER);

        slotsPanel.setOpaque(false);

        statusLabel.setFont(SMALL_FONT);
        statusLabel.setForeground(TITLE_BROWN);
    }

    @Override
    public void doLayout() {
        final int w = getWidth();
        final int h = getHeight();
        place(titleLabel, TITLE_AREA, w, h);
        place(searchBox, SEARCH_AREA, w, h);
        place(slotsPanel, SLOTS_AREA, w, h);
        place(sortPanel, SORT_AREA, w, h);
        place(statusLabel, STATUS_AREA, w, h);

        final int arrowY = (int) (ARROW_CENTER_Y * h) - ARROW_SIZE / 2;
        previousButton.setBounds((int) (LEFT_ARROW_CENTER_X * w) - ARROW_SIZE / 2,
                arrowY, ARROW_SIZE, ARROW_SIZE);
        nextButton.setBounds((int) (RIGHT_ARROW_CENTER_X * w) - ARROW_SIZE / 2,
                arrowY, ARROW_SIZE, ARROW_SIZE);
    }

    private static void place(Component component, double[] area, int width, int height) {
        component.setBounds((int) (area[0] * width), (int) (area[1] * height),
                (int) (area[2] * width), (int) (area[3] * height));
    }

    @Override
    public Dimension getPreferredSize() {
        if (backgroundImage == null) {
            return DEFAULT_SIZE;
        }
        // open at the artwork's proportions, but never wider than MAX_PREFERRED_WIDTH
        final double scale = Math.min(1.0, MAX_PREFERRED_WIDTH / (double) backgroundImage.getWidth());
        return new Dimension((int) (backgroundImage.getWidth() * scale),
                (int) (backgroundImage.getHeight() * scale));
    }

    @Override
    protected void paintComponent(Graphics g) {
        final Graphics2D g2 = (Graphics2D) g.create();
        final int w = getWidth();
        final int h = getHeight();
        if (backgroundImage != null) {
            // nearest-neighbour keeps pixel art crisp when the window is resized
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(backgroundImage, 0, 0, w, h, null);
        } else {
            // no artwork found: cream gradient with a plain brown shelf
            g2.setPaint(new GradientPaint(0, 0, BACKGROUND_TOP, 0, h, BACKGROUND_BOTTOM));
            g2.fillRect(0, 0, w, h);
            g2.setColor(SHELF_BROWN);
            g2.fillRect((int) (FALLBACK_SHELF_AREA[0] * w), (int) (FALLBACK_SHELF_AREA[1] * h),
                    (int) (FALLBACK_SHELF_AREA[2] * w), (int) (FALLBACK_SHELF_AREA[3] * h));
        }
        g2.dispose();
    }

    private static BufferedImage loadBackground() {
        try (InputStream in = BookshelfView.class.getResourceAsStream(BACKGROUND_PATH)) {
            if (in != null) {
                return ImageIO.read(in);
            }
            System.err.println("Background image not found: " + BACKGROUND_PATH);
        } catch (Exception e) {
            System.err.println("Could not load " + BACKGROUND_PATH + ": " + e.getMessage());
        }
        return null;
    }

    private static Font loadPixelFont(float size) {
        try (InputStream in = BookshelfView.class.getResourceAsStream(FONT_PATH)) {
            if (in != null) {
                return Font.createFont(Font.TRUETYPE_FONT, in).deriveFont(size);
            }
            System.err.println("Pixel font not found: " + FONT_PATH + " (using monospaced instead)");
        } catch (Exception e) {
            System.err.println("Could not load " + FONT_PATH + ": " + e.getMessage());
        }
        return new Font(Font.MONOSPACED, Font.BOLD, Math.round(size));
    }

    private static String describe(SortOption option) {
        switch (option) {
            case TITLE:
                return "Title (A-Z)";
            case AUTHOR:
                return "Author (A-Z)";
            case RATING_HIGH_TO_LOW:
                return "Rating (highest first)";
            case RATING_LOW_TO_HIGH:
                return "Rating (lowest first)";
            case DATE_NEWEST_FIRST:
                return "Date added (newest first)";
            case DATE_OLDEST_FIRST:
                return "Date added (oldest first)";
            default:
                return "Custom order";
        }
    }

    /** Escapes the characters that would be read as HTML inside a JLabel. */
    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ONE BOOK ON THE SHELF

    /** One book slot: its cover, or its title if it has no cover. Click to select it. */
    private class BookSlot extends JPanel {
        BookSlot(String openLibraryId, String title, String author, Integer coverId, Integer rating) {
            setLayout(new BorderLayout());
            setBackground(SLOT_PINK);
            setToolTipText(title + " - " + author
                    + (rating == null ? "" : " (Rating: " + rating + " / 5)"));

            if (coverId == null) {
                final JLabel titleOnly = new JLabel(
                        "<html><div style='text-align:center'>" + escapeHtml(title) + "</div></html>",
                        SwingConstants.CENTER);
                // the pixel font only has basic Latin letters, so fall back for other scripts
                titleOnly.setFont(SMALL_FONT.canDisplayUpTo(title) == -1
                        ? SMALL_FONT : new Font(Font.SANS_SERIF, Font.PLAIN, 10));
                titleOnly.setForeground(TITLE_BROWN);
                add(titleOnly, BorderLayout.CENTER);
            } else {
                final CoverPanel cover = new CoverPanel();
                cover.loadCover(coverId);
                add(cover, BorderLayout.CENTER);
            }

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent evt) {
                    if (onBookSelected != null) {
                        onBookSelected.accept(openLibraryId);
                    }
                }
            });
        }
    }

    /** Pink box until the cover (from Open Library, by cover id) has loaded. */
    private static class CoverPanel extends JPanel {
        private Image image;

        CoverPanel() {
            setBackground(SLOT_PINK);
        }

        void loadCover(Integer coverId) {
            new SwingWorker<BufferedImage, Void>() {
                @Override
                protected BufferedImage doInBackground() throws Exception {
                    return ImageIO.read(new URL("https://covers.openlibrary.org/b/id/" + coverId + "-M.jpg"));
                }

                @Override
                protected void done() {
                    try {
                        image = get();
                        repaint();
                    } catch (Exception ignored) {
                        // keep the pink placeholder
                    }
                }
            }.execute();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (image != null) {
                g.drawImage(image, 0, 0, getWidth(), getHeight(), null);
            }
        }
    }

    // ARROW BUTTONS

    /** A round cream button with a brown arrow, dimmed when disabled. */
    private static class ArrowButton extends JButton {
        private final boolean pointsLeft;

        ArrowButton(boolean pointsLeft) {
            this.pointsLeft = pointsLeft;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            final Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (!isEnabled()) {
                g2.setComposite(AlphaComposite.SrcOver.derive(0.4f));
            }
            final int d = Math.min(getWidth(), getHeight()) - 4;
            final int x = (getWidth() - d) / 2;
            final int y = (getHeight() - d) / 2;
            g2.setColor(ARROW_FILL);
            g2.fillOval(x, y, d, d);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(x, y, d, d);

            final int cx = getWidth() / 2;
            final int cy = getHeight() / 2;
            final int dir = pointsLeft ? -1 : 1;
            g2.setColor(TITLE_BROWN);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(cx - 7 * dir, cy, cx + 7 * dir, cy);
            g2.drawLine(cx + 7 * dir, cy, cx + dir, cy - 6);
            g2.drawLine(cx + 7 * dir, cy, cx + dir, cy + 6);
            g2.dispose();
        }
    }

    // SEARCH BOX HINT

    /** A text field that shows grey hint text while it is empty and not focused. */
    private static class HintField extends JTextField {
        private final String hint;

        HintField(String hint) {
            this.hint = hint;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !hasFocus()) {
                g.setColor(Color.GRAY);
                g.setFont(getFont());
                g.drawString(hint, getInsets().left, (getHeight() + g.getFontMetrics().getAscent()) / 2 - 2);
            }
        }
    }

    // QUICK MANUAL TEST (view only: fills the state by hand, no use case or entity involved)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final SortBookshelfViewModel viewModel = new SortBookshelfViewModel();
            final ViewManagerModel viewManagerModel = new ViewManagerModel();
            final BookshelfView view = new BookshelfView(viewModel, viewManagerModel);

            // Pretend a presenter loaded some sorted books into the state (9 books = 2 pages).
            final List<String> ids = new ArrayList<>();
            final List<String> titles = new ArrayList<>();
            final List<String> authors = new ArrayList<>();
            final List<Integer> coverIds = new ArrayList<>();
            final List<Integer> ratings = new ArrayList<>();
            ids.add("OL45804W");
            titles.add("Fantastic Mr Fox");
            authors.add("Roald Dahl");
            coverIds.add(8739161);
            ratings.add(5);
            for (int i = 1; i <= 8; i++) {
                ids.add("OL" + i + "W");
                titles.add("Book " + i);
                authors.add("Author " + i);
                coverIds.add(null);
                ratings.add(i % 3 == 0 ? null : i % 6);
            }

            final SortBookshelfState state = viewModel.getState();
            state.setOpenLibraryIds(ids);
            state.setTitles(titles);
            state.setAuthors(authors);
            state.setCoverIds(coverIds);
            state.setRatings(ratings);
            viewModel.setState(state);
            viewModel.notifyStateChanged();

            view.setOnBookSelected(id -> System.out.println("Selected " + id));
            view.setOnSearch(text -> System.out.println("Search: " + text));

            final JFrame frame = new JFrame("My Bookshelf");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(view);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}