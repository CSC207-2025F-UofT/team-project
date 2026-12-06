package view;

import entity.Activity;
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

    private static final Color PURPLE =
            new Color(105, 91, 190);

    private final CreateActivityController createController;
    private final GetActivitiesController getController;
    private final UpdateActivityController updateController;
    private final DeleteActivityController deleteController;

    private final ActivitySchedulingViewModel viewModel;
    private final Supplier<String> userIdSupplier;

    private String tripId;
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

        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(20, 25, 20, 25));

        JPanel header = new JPanel(new BorderLayout());

        JLabel title = new JLabel("Activity Scheduling");
        title.setFont(new Font(
                "SansSerif", Font.BOLD, 25));

        JPanel headerButtons =
                new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton addButton = new JButton("Add Activity");
        addButton.setForeground(Color.BLACK);
        addButton.addActionListener(e -> addActivity());

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshActivities());


        JButton discoverButton =
                new JButton("Discover Activities");

        discoverButton.setForeground(Color.BLACK);

        discoverButton.addActionListener(
                e -> openRecommendations.run());

        headerButtons.add(discoverButton);
        headerButtons.add(addButton);
        headerButtons.add(refreshButton);


        header.add(title, BorderLayout.WEST);
        header.add(headerButtons, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        activitiesPanel.setLayout(
                new BoxLayout(activitiesPanel, BoxLayout.Y_AXIS));

        JScrollPane scrollPane =
                new JScrollPane(activitiesPanel);

        scrollPane.setBorder(null);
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


    public void setTripId(String tripId) {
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

    private void addActivity() {
        if (!hasValidContext()) {
            return;
        }

        ActivityForm form = new ActivityForm(null);

        if (!form.showDialog(this, "Add Activity")) {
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
                    form.getDescription()
            );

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

        if (!form.showDialog(this, "Edit Activity")) {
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
                    form.getDescription()
            );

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
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        deleteController.execute(
                userIdSupplier.get(),
                activity.getActivityId()
        );

        if (viewModel.getError().isEmpty()) {
            refreshActivities();
        }
    }

    private JPanel createActivityCard(Activity activity) {
        JPanel card = new JPanel(new BorderLayout(10, 5));

        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 225, 235)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 125));

        JLabel nameLabel =
                new JLabel(activity.getName());

        nameLabel.setForeground(PURPLE);
        nameLabel.setFont(new Font(
                "SansSerif", Font.BOLD, 16));

        JLabel dateLabel = new JLabel(
                activity.getDate()
                        + "  |  "
                        + activity.getStartTime()
                        + " - "
                        + activity.getEndTime());

        dateLabel.setForeground(Color.DARK_GRAY);

        JLabel locationLabel = new JLabel(
                "Location: " + activity.getLocation());

        locationLabel.setForeground(Color.DARK_GRAY);

        JPanel information = new JPanel();
        information.setLayout(
                new BoxLayout(information, BoxLayout.Y_AXIS));
        information.setOpaque(false);

        information.add(nameLabel);
        information.add(Box.createVerticalStrut(5));
        information.add(dateLabel);
        information.add(Box.createVerticalStrut(5));
        information.add(locationLabel);

        if (!activity.getDescription().isEmpty()) {
            JLabel descriptionLabel = new JLabel(
                    activity.getDescription());
            descriptionLabel.setForeground(Color.GRAY);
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

        JPanel buttons =
                new JPanel(new FlowLayout(FlowLayout.RIGHT));

        buttons.setOpaque(false);
        buttons.add(editButton);
        buttons.add(deleteButton);

        card.add(information, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.EAST);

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
                activitiesPanel.add(new JLabel(
                        "No activities yet. Add your first activity!"));
            } else {
                for (Activity activity : activities) {
                    activitiesPanel.add(
                            createActivityCard(activity));

                    activitiesPanel.add(
                            Box.createVerticalStrut(10));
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
            SwingUtilities.invokeLater(this::updateActivities);
        }
    }

    private static class ActivityForm {

        private final JTextField name = new JTextField(20);
        private final JTextField date = new JTextField(20);
        private final JTextField start = new JTextField(20);
        private final JTextField end = new JTextField(20);
        private final JTextField location = new JTextField(20);
        private final JTextField description =
                new JTextField(20);

        ActivityForm(Activity activity) {
            if (activity != null) {
                name.setText(activity.getName());
                date.setText(activity.getDate().toString());
                start.setText(
                        activity.getStartTime().toString());
                end.setText(
                        activity.getEndTime().toString());
                location.setText(activity.getLocation());
                description.setText(
                        activity.getDescription());
            } else {
                date.setText(LocalDate.now().toString());
                start.setText("09:00");
                end.setText("10:00");
            }
        }

        boolean showDialog(Component parent, String title) {
            JPanel panel = new JPanel(
                    new GridLayout(6, 2, 8, 8));

            panel.add(new JLabel("Activity Name:"));
            panel.add(name);

            panel.add(new JLabel("Date (YYYY-MM-DD):"));
            panel.add(date);

            panel.add(new JLabel("Start Time (HH:mm):"));
            panel.add(start);

            panel.add(new JLabel("End Time (HH:mm):"));
            panel.add(end);

            panel.add(new JLabel("Location:"));
            panel.add(location);

            panel.add(new JLabel("Description:"));
            panel.add(description);

            return JOptionPane.showConfirmDialog(
                    parent,
                    panel,
                    title,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            ) == JOptionPane.OK_OPTION;
        }

        String getName() {
            return name.getText();
        }

        LocalDate getDate() {
            return LocalDate.parse(date.getText().trim());
        }

        LocalTime getStartTime() {
            return LocalTime.parse(start.getText().trim());
        }

        LocalTime getEndTime() {
            return LocalTime.parse(end.getText().trim());
        }

        String getLocation() {
            return location.getText();
        }

        String getDescription() {
            return description.getText();
        }
    }
}
