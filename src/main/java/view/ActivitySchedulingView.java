package view;

import entity.Activity;
import entity.Trip;
import interface_adapter.activity_scheduling.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Supplier;

public class ActivitySchedulingView extends JPanel
        implements PropertyChangeListener {

    private static final Color PURPLE = new Color(105, 91, 190);
    private static final Color BACKGROUND = new Color(248, 249, 253);
    private static final Color MUTED = new Color(92, 99, 118);

    private final CreateActivityController createController;
    private final GetActivitiesController getController;
    private final UpdateActivityController updateController;
    private final DeleteActivityController deleteController;
    private final ActivitySchedulingViewModel viewModel;
    private final Supplier<String> userIdSupplier;

    private String tripId;
    private Trip trip;
    private Runnable openRecommendations = () -> {};

    private final JPanel activitiesPanel = new JPanel();
    private final JLabel statusLabel = new JLabel(" ");

    public ActivitySchedulingView(
            CreateActivityController createController,
            GetActivitiesController getController,
            UpdateActivityController updateController,
            DeleteActivityController deleteController,
            ActivitySchedulingViewModel viewModel,
            Supplier<String> userIdSupplier,
            String initialTripId) {

        this.createController = createController;
        this.getController = getController;
        this.updateController = updateController;
        this.deleteController = deleteController;
        this.viewModel = viewModel;
        this.userIdSupplier = userIdSupplier;
        this.tripId = initialTripId;

        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(0, 18));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);

        JPanel headingText = new JPanel();
        headingText.setOpaque(false);
        headingText.setLayout(
                new BoxLayout(headingText, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Activity Scheduling");
        title.setFont(
                new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(new Color(45, 43, 62));

        JLabel subtitle = new JLabel(
                "Plan memorable experiences for your trip.");
        subtitle.setFont(
                new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(MUTED);

        headingText.add(title);
        headingText.add(Box.createVerticalStrut(7));
        headingText.add(subtitle);

        heading.add(headingText, BorderLayout.WEST);

        // Discover Activities panel
        JPanel discoverPanel =
                new JPanel(new BorderLayout(20, 0));
        discoverPanel.setBackground(
                new Color(239, 235, 250));
        discoverPanel.setBorder(
                new EmptyBorder(20, 24, 20, 24));

        JPanel discoverText = new JPanel();
        discoverText.setOpaque(false);
        discoverText.setLayout(
                new BoxLayout(discoverText, BoxLayout.Y_AXIS));

        JLabel discoverTitle = new JLabel(
                "Find your next adventure");
        discoverTitle.setFont(
                new Font("SansSerif", Font.BOLD, 18));
        discoverTitle.setForeground(PURPLE);

        JLabel discoverSubtitle = new JLabel(
                "Explore recommended places for your destination.");
        discoverSubtitle.setForeground(
                new Color(93, 87, 115));

        discoverText.add(discoverTitle);
        discoverText.add(Box.createVerticalStrut(7));
        discoverText.add(discoverSubtitle);

        JButton discoverButton =
                new JButton("Discover Activities");
        RoamlyStyle.primary(discoverButton);
        discoverButton.addActionListener(
                e -> openRecommendations.run());

        discoverPanel.add(
                discoverText, BorderLayout.CENTER);
        discoverPanel.add(
                discoverButton, BorderLayout.EAST);

        // List header
        JPanel listHeader =
                new JPanel(new BorderLayout(15, 0));
        listHeader.setOpaque(false);

        JPanel listHeading = new JPanel();
        listHeading.setOpaque(false);
        listHeading.setLayout(
                new BoxLayout(listHeading, BoxLayout.Y_AXIS));

        JLabel listTitle =
                new JLabel("Your Activities");
        listTitle.setFont(
                new Font("SansSerif", Font.BOLD, 20));

        JLabel listSubtitle =
                new JLabel("Your planned itinerary");
        listSubtitle.setForeground(MUTED);

        listHeading.add(listTitle);
        listHeading.add(Box.createVerticalStrut(5));
        listHeading.add(listSubtitle);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(
                e -> refreshActivities());

        JButton addButton =
                new JButton("+ Add Activity");
        RoamlyStyle.primary(addButton);
        addButton.addActionListener(
                e -> addActivity());

        actions.add(refreshButton);
        actions.add(addButton);

        listHeader.add(listHeading, BorderLayout.WEST);
        listHeader.add(actions, BorderLayout.EAST);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(
                new BoxLayout(top, BoxLayout.Y_AXIS));

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        discoverPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        listHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(heading);
        top.add(Box.createVerticalStrut(22));
        top.add(discoverPanel);
        top.add(Box.createVerticalStrut(25));
        top.add(listHeader);

        add(top, BorderLayout.NORTH);

        activitiesPanel.setLayout(
                new BoxLayout(activitiesPanel, BoxLayout.Y_AXIS));
        activitiesPanel.setBackground(BACKGROUND);

        JScrollPane scrollPane =
                new JScrollPane(activitiesPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BACKGROUND);
        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        statusLabel.setHorizontalAlignment(
                SwingConstants.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        if (tripId != null && !tripId.trim().isEmpty()) {
            refreshActivities();
        } else {
            statusLabel.setText("Select a trip first.");
        }
    }

    public void setOpenRecommendations(
            Runnable openRecommendations) {
        this.openRecommendations =
                java.util.Objects.requireNonNull(
                        openRecommendations);
    }

    /**
     * Shows the itinerary for the given trip, or clears the screen when trip is null.
     * Knowing the whole trip lets new activities default to a date during it.
     */
    public void setTrip(Trip trip) {
        this.trip = trip;
        setTripId(trip == null ? null : trip.getTripId());
    }

    public void setTripId(String tripId) {
        if (trip != null && !trip.getTripId().equals(tripId)) {
            trip = null;
        }
        this.tripId = tripId;

        viewModel.setActivities(
                java.util.Collections.emptyList());
        viewModel.setError("");
        viewModel.setSuccessMessage("");

        activitiesPanel.removeAll();
        activitiesPanel.revalidate();
        activitiesPanel.repaint();

        if (tripId == null || tripId.trim().isEmpty()) {
            statusLabel.setText("Select a trip first.");
        } else {
            refreshActivities();
        }
    }

    public void refreshActivities() {
        if (!hasValidContext()) {
            return;
        }

        getController.execute(
                userIdSupplier.get(), tripId);
    }

    private boolean hasValidContext() {
        String userId = userIdSupplier.get();

        if (userId == null || userId.trim().isEmpty()) {
            activitiesPanel.removeAll();
            activitiesPanel.revalidate();
            activitiesPanel.repaint();
            showError("Please log in first.");
            return false;
        }

        if (tripId == null || tripId.trim().isEmpty()) {
            activitiesPanel.removeAll();
            activitiesPanel.revalidate();
            activitiesPanel.repaint();
            showError("Please select a trip.");
            return false;
        }

        return true;
    }

    /**
     * Lets the user add a recommended place to this trip's itinerary. Opens the activity form
     * filled in with the place's details, over the given parent component.
     *
     * @return true if the activity was saved
     */
    public boolean addRecommendedActivity(
            Component parent,
            String name,
            String location,
            String description) {

        String userId = userIdSupplier.get();
        if (userId == null || userId.trim().isEmpty()
                || tripId == null || tripId.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    parent, "Please select a trip first.");
            return false;
        }

        ActivityForm form = new ActivityForm(defaultDate());
        form.prefill(name, location, description);

        if (!form.showDialog(parent,
                "Add Recommended Activity",
                "Add this place to your trip itinerary.",
                "Add Activity")) {
            return false;
        }

        // Clear any earlier message so this call's result is the one we read.
        viewModel.setError("");
        viewModel.setSuccessMessage("");

        createController.execute(
                userId,
                tripId,
                form.getName(),
                form.getDate(),
                form.getStartTime(),
                form.getEndTime(),
                form.getLocation(),
                form.getDescription());

        if (!viewModel.getError().isEmpty()) {
            JOptionPane.showMessageDialog(
                    parent, viewModel.getError(),
                    "Unable to Add Activity",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }

        refreshActivities();
        return true;
    }

    private LocalDate defaultDate() {
        LocalDate today = LocalDate.now();
        return trip == null ? today : trip.dateDuringTrip(today);
    }

    private void addActivity() {
        if (!hasValidContext()) {
            return;
        }

        ActivityForm form = new ActivityForm(defaultDate());

        if (!form.showDialog(this, "Add Activity",
                "Add a new experience to your trip itinerary.",
                "Add Activity")) {
            return;
        }

        try {
            createController.execute(
                    userIdSupplier.get(),
                    tripId,
                    form.getName(),
                    form.getDate(),
                    form.getStartTime(),
                    form.getEndTime(),
                    form.getLocation(),
                    form.getDescription());

            if (viewModel.getError().isEmpty()) {
                refreshActivities();
            }

        } catch (DateTimeParseException e) {
            showError("Invalid date or time format.");
        }
    }

    private void editActivity(Activity activity) {
        if (!hasValidContext()) {
            return;
        }

        ActivityForm form = new ActivityForm(activity);

        if (!form.showDialog(this, "Edit Activity",
                "Update your scheduled activity.",
                "Save Changes")) {
            return;
        }

        try {
            updateController.execute(
                    userIdSupplier.get(),
                    activity.getActivityId(),
                    form.getName(),
                    form.getDate(),
                    form.getStartTime(),
                    form.getEndTime(),
                    form.getLocation(),
                    form.getDescription());

            if (viewModel.getError().isEmpty()) {
                refreshActivities();
            }

        } catch (DateTimeParseException e) {
            showError("Invalid date or time format.");
        }
    }

    private void deleteActivity(Activity activity) {
        if (!hasValidContext()) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete " + activity.getName() + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        deleteController.execute(
                userIdSupplier.get(),
                activity.getActivityId());

        if (viewModel.getError().isEmpty()) {
            refreshActivities();
        }
    }

    private JPanel createActivityCard(Activity activity) {
        JPanel card = new JPanel(
                new BorderLayout(10, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 228, 238)),
                        new EmptyBorder(16, 18, 16, 18)));

        JLabel nameLabel =
                new JLabel(activity.getName());
        nameLabel.setForeground(PURPLE);
        nameLabel.setFont(
                new Font("SansSerif", Font.BOLD, 17));

        JLabel dateLabel = new JLabel(
                activity.getDate()
                        + "  |  "
                        + activity.getStartTime()
                        + " - "
                        + activity.getEndTime());

        dateLabel.setForeground(MUTED);

        JLabel locationLabel = new JLabel(
                "Location: " + activity.getLocation());
        locationLabel.setForeground(MUTED);

        JPanel information = new JPanel();
        information.setLayout(
                new BoxLayout(information, BoxLayout.Y_AXIS));
        information.setOpaque(false);

        information.add(nameLabel);
        information.add(Box.createVerticalStrut(7));
        information.add(dateLabel);
        information.add(Box.createVerticalStrut(5));
        information.add(locationLabel);

        if (!activity.getDescription().isEmpty()) {
            JLabel descriptionLabel =
                    new JLabel(activity.getDescription());
            descriptionLabel.setForeground(Color.GRAY);
            information.add(
                    Box.createVerticalStrut(5));
            information.add(descriptionLabel);
        }

        JButton editButton = new JButton("Edit");
        editButton.addActionListener(
                e -> editActivity(activity));

        JButton deleteButton = new JButton("Delete");
        deleteButton.setForeground(
                new Color(170, 40, 50));
        deleteButton.addActionListener(
                e -> deleteActivity(activity));

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(editButton);
        buttons.add(deleteButton);

        card.add(information, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.EAST);

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE,
                        Math.max(135,
                                card.getPreferredSize().height)));

        return card;
    }

    private void updateActivities() {
        activitiesPanel.removeAll();

        if (!viewModel.getError().isEmpty()) {
            showError(viewModel.getError());
        } else {
            statusLabel.setText(" ");

            List<Activity> activities =
                    viewModel.getActivities();

            if (activities.isEmpty()) {
                JPanel emptyCard = new JPanel();
                emptyCard.setLayout(
                        new BoxLayout(emptyCard,
                                BoxLayout.Y_AXIS));
                emptyCard.setBackground(Color.WHITE);
                emptyCard.setBorder(
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(
                                        new Color(225, 228, 238)),
                                new EmptyBorder(35, 30, 35, 30)));

                JLabel emptyTitle =
                        new JLabel("No activities planned yet");
                emptyTitle.setFont(
                        new Font("SansSerif", Font.BOLD, 18));
                emptyTitle.setForeground(PURPLE);

                JLabel emptyText = new JLabel(
                        "Start by adding an activity or exploring recommendations.");
                emptyText.setForeground(MUTED);

                emptyTitle.setAlignmentX(
                        Component.CENTER_ALIGNMENT);
                emptyText.setAlignmentX(
                        Component.CENTER_ALIGNMENT);

                emptyCard.add(emptyTitle);
                emptyCard.add(
                        Box.createVerticalStrut(10));
                emptyCard.add(emptyText);
                emptyCard.setMaximumSize(
                        new Dimension(Integer.MAX_VALUE, 180));

                activitiesPanel.add(emptyCard);

            } else {
                for (Activity activity : activities) {
                    activitiesPanel.add(
                            createActivityCard(activity));
                    activitiesPanel.add(
                            Box.createVerticalStrut(12));
                }
            }
        }

        activitiesPanel.revalidate();
        activitiesPanel.repaint();
    }

    private void showError(String message) {
        statusLabel.setForeground(Color.RED);
        statusLabel.setText(message);
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if (SwingUtilities.isEventDispatchThread()) {
            updateActivities();
        } else {
            SwingUtilities.invokeLater(
                    this::updateActivities);
        }
    }

    private static class ActivityForm {

        private final JTextField name =
                new JTextField(20);
        private final JTextField date =
                new JTextField(20);
        private final JTextField start =
                new JTextField(20);
        private final JTextField end =
                new JTextField(20);
        private final JTextField location =
                new JTextField(20);
        private final JTextField description =
                new JTextField(20);

        // A blank form for a new activity on the given date.
        ActivityForm(LocalDate defaultDate) {
            date.setText(defaultDate.toString());
            start.setText("09:00");
            end.setText("10:00");
        }

        // A form filled in with an existing activity, for editing.
        ActivityForm(Activity activity) {
            name.setText(activity.getName());
            date.setText(
                    activity.getDate().toString());
            start.setText(
                    activity.getStartTime().toString());
            end.setText(
                    activity.getEndTime().toString());
            location.setText(activity.getLocation());
            description.setText(
                    activity.getDescription());
        }

        void prefill(String nameText, String locationText,
                     String descriptionText) {
            name.setText(nameText == null ? "" : nameText);
            location.setText(locationText == null ? "" : locationText);
            description.setText(
                    descriptionText == null ? "" : descriptionText);
        }

        boolean showDialog(Component parent, String title,
                           String subtitle, String submitText) {

            return RoamlyFormDialog.show(
                    parent,
                    title,
                    subtitle,
                    submitText,
                    new String[] {
                            "Activity Name",
                            "Date (YYYY-MM-DD)",
                            "Start Time (HH:mm)",
                            "End Time (HH:mm)",
                            "Location",
                            "Description"
                    },
                    new JComponent[] {
                            name, date, start, end,
                            location, description
                    },
                    () -> {
                        if (name.getText().trim().isEmpty()) {
                            return "Please enter an activity name.";
                        }

                        try {
                            LocalDate.parse(date.getText().trim());

                            LocalTime startTime = LocalTime.parse(
                                    start.getText().trim());
                            LocalTime endTime = LocalTime.parse(
                                    end.getText().trim());

                            if (!endTime.isAfter(startTime)) {
                                return "End Time must be after Start Time.";
                            }

                        } catch (DateTimeParseException e) {
                            return "Use YYYY-MM-DD for dates and HH:mm for times.";
                        }

                        return null;
                    }
            );
        }

        String getName() {
            return name.getText();
        }

        LocalDate getDate() {
            return LocalDate.parse(
                    date.getText().trim());
        }

        LocalTime getStartTime() {
            return LocalTime.parse(
                    start.getText().trim());
        }

        LocalTime getEndTime() {
            return LocalTime.parse(
                    end.getText().trim());
        }

        String getLocation() {
            return location.getText();
        }

        String getDescription() {
            return description.getText();
        }
    }
}
