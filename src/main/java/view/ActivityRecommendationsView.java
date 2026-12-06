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
            new JLabel("Click Find Recommendations to explore.");

    private final JComboBox<String> categoryFilter =
            new JComboBox<>();

    private final JButton searchButton =
            new JButton("Find Recommendations");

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

        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel header = new JPanel(new BorderLayout(10, 10));

        titleLabel.setFont(
                new Font("SansSerif", Font.BOLD, 23));

        searchButton.addActionListener(
                e -> searchRecommendations());

        JPanel tools =
                new JPanel(new FlowLayout(FlowLayout.RIGHT));

        categoryFilter.addItem("All Types");

        categoryFilter.addActionListener(
                e -> showResults());

        tools.add(categoryFilter);
        tools.add(searchButton);

        header.add(titleLabel, BorderLayout.WEST);
        header.add(tools, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        resultsPanel.setLayout(
                new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));

        JScrollPane scrollPane =
                new JScrollPane(resultsPanel);

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        add(statusLabel, BorderLayout.SOUTH);
    }


    public String getTripId() {
        return tripId;
    }

    public void setTripId(String tripId) {
        this.tripId = tripId;
        generation++;

        viewModel.clear();
        titleLabel.setText("Discover Activities");
        statusLabel.setText(
                "Click Find Recommendations to explore.");

        categoryFilter.removeAllItems();
        categoryFilter.addItem("All Types");

        resultsPanel.removeAll();
        resultsPanel.revalidate();
        resultsPanel.repaint();

        searchButton.setEnabled(true);
    }

    public void setAddToTrip(
            Consumer<RecommendedActivity> callback) {

        this.addToTrip =
                java.util.Objects.requireNonNull(callback);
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
        final int requestGeneration = ++generation;

        searchButton.setEnabled(false);
        statusLabel.setText("Searching recommendations...");

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() {
                controller.execute(userId, selectedTrip);
                return null;
            }

            @Override
            protected void done() {
                if (requestGeneration != generation) {
                    return;
                }

                searchButton.setEnabled(true);

                try {
                    get();
                } catch (Exception e) {
                    statusLabel.setText(
                            "Unable to load recommendations.");
                    return;
                }

                updateFromModel();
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

        titleLabel.setText(
                "Discover " + destination);

        categoryFilter.removeAllItems();
        categoryFilter.addItem("All Types");

        for (RecommendedActivity activity :
                viewModel.getRecommendations()) {

            String category = activity.getCategory();

            boolean found = false;

            for (int i = 0;
                 i < categoryFilter.getItemCount(); i++) {

                if (category.equals(
                        categoryFilter.getItemAt(i))) {
                    found = true;
                    break;
                }
            }

            if (!found) {
                categoryFilter.addItem(category);
            }
        }

        showResults();
    }

    private void showResults() {
        resultsPanel.removeAll();

        List<RecommendedActivity> recommendations =
                viewModel.getRecommendations();

        String selected =
                (String) categoryFilter.getSelectedItem();

        int count = 0;

        for (RecommendedActivity activity : recommendations) {

            if (selected != null
                    && !selected.equals("All Types")
                    && !selected.equals(activity.getCategory())) {
                continue;
            }

            resultsPanel.add(createCard(activity));
            resultsPanel.add(
                    Box.createVerticalStrut(12));

            count++;
        }

        statusLabel.setText(
                count + " recommended activities");

        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    private JPanel createCard(
            RecommendedActivity activity) {

        System.out.println(
                "[IMAGE CHECK] Activity: " + activity.getName()
                        + ", hasPhoto: " + activity.hasPhoto()
                        + ", photoService: " + (photoService != null)
        );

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
