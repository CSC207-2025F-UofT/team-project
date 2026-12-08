package view;

import data_access.GooglePlacePhotoService;
import entity.RecommendedActivity;
import interface_adapter.activity_recommendation.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.net.URI;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ActivityRecommendationsView extends JPanel
        implements PropertyChangeListener {

    private static final Color PURPLE =
            new Color(105, 91, 190);

    private final GetRecommendationsController controller;
    private final ActivityRecommendationsViewModel viewModel;
    private final GooglePlacePhotoService photoService;
    private final Supplier<String> userIdSupplier;

    private final JPanel resultsPanel = new JPanel();
    private final JLabel titleLabel =
            new JLabel("Discover Activities");
    private final JLabel statusLabel =
            new JLabel("Open a trip to explore places nearby.");

    private final JComboBox<String> categoryFilter =
            new JComboBox<>();


    private final JButton searchButton =
            new JButton("Search Places");

    private final JTextField searchField =
            new JTextField(20);

    private String loadedTripId;
    private boolean suppressCategoryEvents = false;

    private String tripId;
    private int generation = 0;

    private Consumer<RecommendedActivity> addToTrip =
            activity -> {};

    public ActivityRecommendationsView(
            GetRecommendationsController controller,
            ActivityRecommendationsViewModel viewModel,
            GooglePlacePhotoService photoService,
            Supplier<String> userIdSupplier) {

        this.controller = controller;
        this.viewModel = viewModel;
        this.photoService = photoService;
        this.userIdSupplier = userIdSupplier;

        viewModel.addPropertyChangeListener(this);


        // Roamly lavender / white dashboard theme
        setLayout(new BorderLayout(0, 16));
        setBackground(RoamlyStyle.BACKGROUND);
        setBorder(new EmptyBorder(24, 30, 24, 30));

        JPanel header = new JPanel(new BorderLayout(0, 16));
        header.setBackground(Color.WHITE);
        header.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 228, 238)),
                        new EmptyBorder(22, 24, 22, 24)
                )
        );

        JPanel headingPanel = new JPanel(
                new BorderLayout(10, 5));
        headingPanel.setOpaque(false);

        titleLabel.setFont(
                new Font("SansSerif", Font.BOLD, 26));
        titleLabel.setForeground(PURPLE);

        JLabel subtitle = new JLabel(
                "Discover places worth visiting on your trip.");
        subtitle.setForeground(new Color(92, 99, 118));

        headingPanel.add(titleLabel, BorderLayout.NORTH);
        headingPanel.add(subtitle, BorderLayout.SOUTH);

        header.add(headingPanel, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(
                new BorderLayout(12, 0));
        searchPanel.setOpaque(false);

        searchField.setFont(
                new Font("SansSerif", Font.PLAIN, 15));
        searchField.setToolTipText(
                "Try: sushi, shopping, art, hiking...");
        searchField.setPreferredSize(
                new Dimension(350, 38));

        searchField.addActionListener(
                e -> searchRecommendations());

        searchButton.setFont(
                new Font("SansSerif", Font.BOLD, 14));
        RoamlyStyle.primary(searchButton);

        searchButton.addActionListener(
                e -> searchRecommendations());

        searchPanel.add(
                searchField, BorderLayout.CENTER);
        searchPanel.add(
                searchButton, BorderLayout.EAST);

        JPanel filters = new JPanel(
                new BorderLayout(10, 5));
        filters.setOpaque(false);

        JLabel filterLabel =
                new JLabel("Explore by category");
        filterLabel.setForeground(
                new Color(92, 99, 118));

        categoryFilter.addItem("For You");
        categoryFilter.addItem("Top Rated");
        categoryFilter.addItem("Restaurants");
        categoryFilter.addItem("Art & Museums");
        categoryFilter.addItem("Nature & Parks");
        categoryFilter.addItem("Culture & Landmarks");

        categoryFilter.setFont(
                new Font("SansSerif", Font.BOLD, 14));
        categoryFilter.setBackground(Color.WHITE);
        categoryFilter.setForeground(PURPLE);

        categoryFilter.addActionListener(e -> {
            if (!suppressCategoryEvents && tripId != null) {
                searchField.setText("");
                searchRecommendations();
            }
        });

        filters.add(filterLabel, BorderLayout.WEST);
        filters.add(categoryFilter, BorderLayout.CENTER);

        JPanel controls = new JPanel();
        controls.setOpaque(false);
        controls.setLayout(
                new BoxLayout(controls, BoxLayout.Y_AXIS));

        searchPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        filters.setAlignmentX(Component.LEFT_ALIGNMENT);

        controls.add(searchPanel);
        controls.add(Box.createVerticalStrut(14));
        controls.add(filters);

        header.add(controls, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        resultsPanel.setLayout(
                new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setBackground(
                RoamlyStyle.BACKGROUND);

        JScrollPane scrollPane =
                new JScrollPane(resultsPanel);

        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(
                RoamlyStyle.BACKGROUND);
        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        statusLabel.setForeground(
                new Color(92, 99, 118));
        statusLabel.setBorder(
                new EmptyBorder(6, 4, 6, 4));

        add(statusLabel, BorderLayout.SOUTH);

    }


    public String getTripId() {
        return tripId;
    }

    public void setTripId(String tripId) {
        if (java.util.Objects.equals(this.tripId, tripId)) {
            return;
        }

        this.tripId = tripId;
        this.loadedTripId = null;
        generation++;
        viewModel.clear();

        titleLabel.setText("Discover Activities");
        statusLabel.setText("Explore recommendations for your destination.");

        suppressCategoryEvents = true;
        categoryFilter.setSelectedItem("For You");
        searchField.setText("");
        suppressCategoryEvents = false;

        resultsPanel.removeAll();
        resultsPanel.revalidate();
        resultsPanel.repaint();

        searchButton.setEnabled(true);
        categoryFilter.setEnabled(true);
        searchField.setEnabled(true);
    }

    public void openRecommendations() {
        if (tripId == null || tripId.trim().isEmpty()) {
            statusLabel.setText("Please select a trip first.");
            return;
        }
        if (tripId.equals(loadedTripId) || !searchButton.isEnabled()) {
            return;
        }
        searchRecommendations();
    }

    public void setAddToTrip(
            Consumer<RecommendedActivity> callback) {

        this.addToTrip =
                java.util.Objects.requireNonNull(callback);
    }


    private String getSearchTerm() {

        String custom = searchField.getText().trim();

        if (!custom.isEmpty()) {
            return custom;
        }

        String selected =
                (String) categoryFilter.getSelectedItem();

        if (selected == null) {
            return "popular attractions";
        }

        switch (selected) {
            case "Top Rated":
                return "top rated attractions";
            case "Restaurants":
                return "best restaurants";
            case "Art & Museums":
                return "art galleries and museums";
            case "Nature & Parks":
                return "parks and natural attractions";
            case "Culture & Landmarks":
                return "historic landmarks and cultural attractions";
            default:
                return "popular attractions";
        }
    }


    private void searchRecommendations() {

        if (tripId == null || tripId.trim().isEmpty()) {
            statusLabel.setText("Select a trip first.");
            return;
        }

        String userId = userIdSupplier.get();

        if (userId == null || userId.trim().isEmpty()) {
            statusLabel.setText("Please log in first.");
            return;
        }

        final String selectedTrip = tripId;
        final String searchTerm = getSearchTerm();
        final int requestGeneration = ++generation;

        searchButton.setEnabled(false);
        categoryFilter.setEnabled(false);
        searchField.setEnabled(false);
        statusLabel.setText("Finding places for your trip...");

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() {
                controller.execute(
                        userId,
                        selectedTrip,
                        searchTerm
                );
                return null;
            }

            @Override
            protected void done() {
                if (requestGeneration != generation) {
                    return;
                }

                searchButton.setEnabled(true);
                categoryFilter.setEnabled(true);
                searchField.setEnabled(true);

                try {
                    get();
                } catch (Exception e) {
                    statusLabel.setText(
                            "Unable to load recommendations.");
                    return;
                }

                updateFromModel();
                if (viewModel.getError().isEmpty()) {
                    loadedTripId = selectedTrip;
                }
            }
        }.execute();
    }


    private void updateFromModel() {

        if (!viewModel.getError().isEmpty()) {
            resultsPanel.removeAll();
            resultsPanel.revalidate();
            resultsPanel.repaint();
            statusLabel.setText(viewModel.getError());
            return;
        }

        String destination = viewModel.getDestination();

        titleLabel.setText("Discover " + destination);

        showResults();
    }



    private void showResults() {

        resultsPanel.removeAll();

        List<RecommendedActivity> recommendations =
                viewModel.getRecommendations();

        if (recommendations.isEmpty()) {

            JLabel emptyLabel = new JLabel(
                    "No places found. Try another category or search.");

            emptyLabel.setForeground(Color.GRAY);
            emptyLabel.setFont(
                    new Font("SansSerif", Font.PLAIN, 15));

            resultsPanel.add(emptyLabel);

        } else {

            for (RecommendedActivity activity : recommendations) {

                resultsPanel.add(createCard(activity));

                resultsPanel.add(
                        Box.createVerticalStrut(14));
            }
        }

        statusLabel.setText(
                recommendations.size() + " recommended places");

        resultsPanel.revalidate();
        resultsPanel.repaint();
    }


    private JPanel createCard(
            RecommendedActivity activity) {

        JPanel card = new JPanel(new BorderLayout(14, 8));

        card.setBackground(Color.WHITE);
        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(220, 225, 235)),
                        new EmptyBorder(12, 12, 12, 12)));

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 190));

        JLabel imageLabel =
                new JLabel("No image available", SwingConstants.CENTER);

        imageLabel.setPreferredSize(
                new Dimension(175, 125));

        imageLabel.setOpaque(true);
        imageLabel.setBackground(
                new Color(235, 237, 245));

        if (activity.hasPhoto() && photoService != null) {
            new SwingWorker<ImageIcon, Void>() {

                @Override
                protected ImageIcon doInBackground() {
                    return photoService.loadPhoto(
                            activity.getPhotoName(),
                            175,
                            125);
                }

                @Override
                protected void done() {
                    if (!imageLabel.isDisplayable()
                            || imageLabel.getParent() == null) {
                        return;
                    }

                    try {
                        ImageIcon image = get();

                        if (image != null) {
                            imageLabel.setIcon(image);
                            imageLabel.setText("");
                        }
                    } catch (Exception ignored) {
                        // Show the default placeholder.
                    }
                }
            }.execute();
        }

        JPanel details = new JPanel();
        details.setLayout(
                new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setOpaque(false);

        JLabel name = new JLabel(activity.getName());
        name.setForeground(PURPLE);
        name.setFont(
                new Font("SansSerif", Font.BOLD, 16));

        JLabel category =
                new JLabel(activity.getCategory());

        JLabel rating = new JLabel(
                String.format(
                        "Google: %.1f / 5 (%d reviews)",
                        activity.getRating(),
                        activity.getReviewCount()));

        JLabel recommendation = new JLabel(
                "Roamly Score: "
                        + activity.getRecommendationScore()
                        + "/100");

        JLabel address =
                new JLabel(activity.getAddress());

        details.add(name);
        details.add(Box.createVerticalStrut(5));
        details.add(category);
        details.add(rating);
        details.add(recommendation);
        details.add(address);

        if (!activity.getPhotoAuthor().isEmpty()) {
            JLabel author = new JLabel(
                    "Photo: " + activity.getPhotoAuthor());

            author.setFont(
                    author.getFont().deriveFont(10f));

            String authorUri =
                    activity.getPhotoAuthorUri();

            if (!authorUri.isEmpty()) {
                author.setForeground(PURPLE);
                author.setCursor(Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

                author.addMouseListener(
                        new MouseAdapter() {
                            @Override
                            public void mouseClicked(
                                    MouseEvent e) {
                                openAuthorLink(authorUri);
                            }
                        });
            }

            details.add(author);
        }

        JButton addButton =
                new JButton("Add to Trip");

        addButton.addActionListener(
                e -> addToTrip.accept(activity));

        JPanel right = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        right.setOpaque(false);
        right.add(addButton);

        card.add(imageLabel, BorderLayout.WEST);
        card.add(details, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);

        return card;
    }

    private void openAuthorLink(String url) {
        try {
            URI uri = URI.create(url);

            if ("https".equalsIgnoreCase(
                    uri.getScheme())
                    && Desktop.isDesktopSupported()) {

                Desktop.getDesktop().browse(uri);
            }
        } catch (Exception ignored) {
            // Do not interrupt the activity view.
        }
    }

    @Override
    public void propertyChange(
            PropertyChangeEvent event) {
        // The search SwingWorker updates the screen in done().
        // Other model changes are handled on the next refresh.
    }
}
