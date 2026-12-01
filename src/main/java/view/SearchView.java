package view;

import interface_adapter.search.SearchController;
import interface_adapter.search.SearchMode;
import interface_adapter.search.SearchResultItem;
import interface_adapter.search.SearchState;
import interface_adapter.search.SearchViewModel;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.ListCellRenderer;
import javax.swing.SwingWorker;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLConnection;
import java.net.URI;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * The search window for the "Search Recipes" use case.
 *
 * Layout:
 *   [ < Back ]            Search Recipes
 *   [ Name v ] [ search field.................. ] [ Search ]
 *   +-----------------------------------------------------+
 *   |  Recipe name 1                                      |
 *   |  Recipe name 2   (click one to open its details)    |
 *   +-----------------------------------------------------+
 *   status message
 */
public class SearchView extends JPanel implements PropertyChangeListener {
    private static final int THUMBNAIL_SIZE = 64;
    private static final int IMAGE_TIMEOUT_MS = 5000;

    private final SearchViewModel viewModel;
    private SearchController searchController;

    // Navigation hooks. Replace with ViewManagerModel calls once the main menu and
    // recipe details views exist.
    private Runnable onBack = () -> { };
    private Consumer<SearchResultItem> onRecipeSelected = item -> { };

    private final JButton backButton = new JButton("\u2190 Back");
    private final JComboBox<SearchMode> modeComboBox = new JComboBox<>(SearchMode.values());
    private final JTextField searchField = new JTextField(25);
    private final JButton searchButton = new JButton("Search");
    private final DefaultListModel<SearchResultItem> listModel = new DefaultListModel<>();
    private final JList<SearchResultItem> resultList = new JList<>(listModel);
    private final JLabel statusLabel = new JLabel(" ");

    private final Map<String, ImageIcon> thumbnails = new HashMap<>();
    private final Set<String> loadingThumbnails = new HashSet<>();
    private final ImageIcon placeholderIcon = createPlaceholderIcon();

    public SearchView(SearchViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildResultsPanel(), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        wireListeners();
    }

    // ---------- layout ----------

    private JPanel buildTopPanel() {
        // Row 1: back button on the left, title centred
        JLabel title = new JLabel(SearchViewModel.TITLE_LABEL, SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.add(backButton, BorderLayout.WEST);
        titleRow.add(title, BorderLayout.CENTER);
        // invisible spacer the same width as the back button keeps the title truly centred
        Component spacer = javax.swing.Box.createRigidArea(backButton.getPreferredSize());
        titleRow.add(spacer, BorderLayout.EAST);

        // Row 2: dropdown + search field + button
        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        JPanel left = new JPanel(new BorderLayout(6, 0));
        left.add(new JLabel("Search by:"), BorderLayout.WEST);
        left.add(modeComboBox, BorderLayout.CENTER);
        searchRow.add(left, BorderLayout.WEST);
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchButton, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.add(titleRow, BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.SOUTH);
        return top;
    }

    private JScrollPane buildResultsPanel() {
        resultList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultList.setFixedCellHeight(THUMBNAIL_SIZE + 12);
        resultList.setCellRenderer(new ResultCellRenderer());

        JScrollPane scrollPane = new JScrollPane(resultList);
        scrollPane.setPreferredSize(new Dimension(520, 360));
        return scrollPane;
    }

    // ---------- behaviour ----------

    private void wireListeners() {
        backButton.addActionListener(e -> onBack.run());

        searchButton.addActionListener(e -> performSearch());
        searchField.addActionListener(e -> performSearch()); // Enter key in the field

        // Click a recipe to open it. We check the click landed on a row, not on empty
        // space below the last row (locationToIndex alone would return the last row).
        resultList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int index = resultList.locationToIndex(e.getPoint());
                if (index >= 0 && resultList.getCellBounds(index, index).contains(e.getPoint())) {
                    openRecipe(listModel.getElementAt(index));
                }
            }
        });
        // Keyboard: Enter opens the selected recipe
        resultList.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && resultList.getSelectedValue() != null) {
                    openRecipe(resultList.getSelectedValue());
                }
            }
        });
        // Hand cursor over rows to hint they are clickable
        resultList.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int index = resultList.locationToIndex(e.getPoint());
                boolean overRow = index >= 0 && resultList.getCellBounds(index, index).contains(e.getPoint());
                resultList.setCursor(Cursor.getPredefinedCursor(overRow ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });
    }

    private void performSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            statusLabel.setText("Please enter something to search for.");
            return;
        }
        if (searchController == null) {
            statusLabel.setText("Search is not available yet.");
            return;
        }
        statusLabel.setText("Searching...");
        searchController.execute(query, (SearchMode) modeComboBox.getSelectedItem());
    }

    private void openRecipe(SearchResultItem item) {
        onRecipeSelected.accept(item);
    }

    /** Called by the view model whenever the presenter publishes a new state. */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (SearchViewModel.STATE_PROPERTY.equals(evt.getPropertyName())) {
            render(viewModel.getState());
        }
    }

    private void render(SearchState state) {
        listModel.clear();
        for (SearchResultItem item : state.getResults()) {
            listModel.addElement(item);
        }
        String message = state.getMessage();
        statusLabel.setText(message == null || message.isEmpty() ? " " : message);
    }

    // ---------- wiring (called from AppBuilder) ----------

    public void setSearchController(SearchController searchController) {
        this.searchController = searchController;
    }

    /** What to do when Back is pressed (e.g. switch to the main menu view). */
    public void setOnBack(Runnable onBack) {
        this.onBack = onBack;
    }

    /** What to do when a recipe is clicked (e.g. open the recipe details view). */
    public void setOnRecipeSelected(Consumer<SearchResultItem> onRecipeSelected) {
        this.onRecipeSelected = onRecipeSelected;
    }
    // ---------- thumbnails ----------

    private static ImageIcon createPlaceholderIcon() {
        BufferedImage image = new BufferedImage(THUMBNAIL_SIZE, THUMBNAIL_SIZE,
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.LIGHT_GRAY);
        g.fillRect(0, 0, THUMBNAIL_SIZE, THUMBNAIL_SIZE);
        g.dispose();
        return new ImageIcon(image);
    }

    /**
     * Downloads one image with connect and read timeouts, so a stalled server
     * cannot hold a background thread forever.
     *
     * @return the image, or null if the data is not a readable image
     * @throws IOException if the connection fails or times out
     */
    private static BufferedImage downloadImage(String imageUrl) throws IOException {
        URLConnection connection = URI.create(imageUrl + "/preview").toURL().openConnection();
        connection.setConnectTimeout(IMAGE_TIMEOUT_MS);
        connection.setReadTimeout(IMAGE_TIMEOUT_MS);
        try (InputStream stream = connection.getInputStream()) {
            return ImageIO.read(stream);
        }
    }

    /**
     * Returns the cached thumbnail, or the placeholder while it loads in the
     * background. Called only on the Swing thread, so the maps need no locking.
     */
    private ImageIcon thumbnailFor(String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            return placeholderIcon;
        }
        ImageIcon cached = thumbnails.get(imageUrl);
        if (cached != null) {
            return cached;
        }
        if (loadingThumbnails.add(imageUrl)) {
            new SwingWorker<ImageIcon, Void>() {
                @Override
                protected ImageIcon doInBackground() throws Exception {
                    BufferedImage image = downloadImage(imageUrl);
                    if (image == null) {
                        return placeholderIcon;
                    }
                    return new ImageIcon(image.getScaledInstance(
                            THUMBNAIL_SIZE, THUMBNAIL_SIZE, Image.SCALE_SMOOTH));
                }

                @Override
                protected void done() {
                    try {
                        thumbnails.put(imageUrl, get());
                    } catch (Exception e) {
                        thumbnails.put(imageUrl, placeholderIcon); // don't retry a broken URL
                    }
                    resultList.repaint();
                }
            }.execute();
        }
        return placeholderIcon;
    }

    /** Draws one result row: thumbnail on the left, name and category stacked on the right. */
    private class ResultCellRenderer extends JPanel implements ListCellRenderer<SearchResultItem> {
        private final JLabel imageLabel = new JLabel();
        private final JLabel nameLabel = new JLabel();
        private final JLabel categoryLabel = new JLabel();

        ResultCellRenderer() {
            super(new BorderLayout(10, 0));
            setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

            nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 14f));
            categoryLabel.setFont(categoryLabel.getFont().deriveFont(Font.PLAIN, 12f));

            JPanel text = new JPanel();
            text.setOpaque(false);
            text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
            text.add(Box.createVerticalGlue());
            text.add(nameLabel);
            text.add(categoryLabel);
            text.add(Box.createVerticalGlue());

            add(imageLabel, BorderLayout.WEST);
            add(text, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends SearchResultItem> list,
                                                      SearchResultItem item, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            imageLabel.setIcon(thumbnailFor(item.getImageUrl()));
            nameLabel.setText(item.getName());
            String category = item.getCategory();
            categoryLabel.setText(category == null || category.isEmpty() ? " " : category);

            setBackground(isSelected ? list.getSelectionBackground() : list.getBackground());
            Color foreground = isSelected ? list.getSelectionForeground() : list.getForeground();
            nameLabel.setForeground(foreground);
            categoryLabel.setForeground(foreground);
            return this;
        }
    }

    public String getViewName() {
        return SearchViewModel.VIEW_NAME;
    }
}
