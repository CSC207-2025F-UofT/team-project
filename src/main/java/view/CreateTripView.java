package view;

import interface_adapter.trip_management.CreateTripController;
import interface_adapter.trip_management.CreateTripViewModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Objects;
import java.util.function.Supplier;

public class CreateTripView extends JPanel
        implements PropertyChangeListener {

    private static final Color PURPLE =
            new Color(105, 91, 190);

    private static final Color BACKGROUND =
            new Color(248, 249, 253);

    private static final Color TEXT_COLOR =
            new Color(36, 42, 58);

    private final CreateTripController controller;
    private final CreateTripViewModel viewModel;
    private final Supplier<String> userIdSupplier;

    private final JTextField destinationField =
            new JTextField(20);

    private final JSpinner startDateSpinner =
            new JSpinner(new SpinnerDateModel());

    private final JSpinner endDateSpinner =
            new JSpinner(new SpinnerDateModel());

    private final JButton createButton =
            new JButton("Create Trip");

    private final JLabel statusLabel =
            new JLabel(" ");

    // Navigation callback, configured by Main.java.
    private Runnable openMyTrips = () -> {};

    // Prevent duplicate navigation or duplicate submissions.
    private boolean creatingTrip = false;

    public CreateTripView(
            CreateTripController controller,
            CreateTripViewModel viewModel,
            Supplier<String> userIdSupplier) {

        this.controller = controller;
        this.viewModel = viewModel;
        this.userIdSupplier = userIdSupplier;

        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(0, 20));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header.
        JPanel header = new JPanel();

        header.setLayout(
                new BoxLayout(header, BoxLayout.Y_AXIS));

        header.setOpaque(false);

        JLabel title =
                new JLabel("Create a New Trip");

        title.setFont(
                new Font("SansSerif", Font.BOLD, 26));

        title.setForeground(TEXT_COLOR);

        JLabel subtitle = new JLabel(
                "Start planning your next adventure.");

        subtitle.setForeground(Color.GRAY);

        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        add(header, BorderLayout.NORTH);

        // Form card.
        JPanel form =
                new JPanel(new GridLayout(0, 2, 15, 15));

        form.setBackground(Color.WHITE);

        form.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 228, 238)),
                        new EmptyBorder(25, 25, 25, 25)
                )
        );

        startDateSpinner.setEditor(
                new JSpinner.DateEditor(
                        startDateSpinner, "yyyy-MM-dd"));

        endDateSpinner.setEditor(
                new JSpinner.DateEditor(
                        endDateSpinner, "yyyy-MM-dd"));

        form.add(new JLabel("Destination:"));
        form.add(destinationField);

        form.add(new JLabel("Start Date:"));
        form.add(startDateSpinner);

        form.add(new JLabel("End Date:"));
        form.add(endDateSpinner);

        // Create Trip button.
        createButton.setBackground(PURPLE);
        createButton.setForeground(Color.WHITE);
        createButton.setOpaque(true);
        createButton.setBorderPainted(false);
        createButton.setFocusPainted(false);

        createButton.setPreferredSize(
                new Dimension(160, 42));

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        actions.setOpaque(false);

        // Only one button.
        actions.add(createButton);

        JPanel content =
                new JPanel(new BorderLayout(0, 15));

        content.setOpaque(false);

        content.add(form, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);

        statusLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        add(statusLabel, BorderLayout.SOUTH);

        createButton.addActionListener(e -> createTrip());
    }

    // Main.java provides navigation to My Trips.
    public void setOpenMyTrips(Runnable openMyTrips) {
        this.openMyTrips =
                Objects.requireNonNull(openMyTrips);
    }

    private void createTrip() {

        if (creatingTrip) {
            return;
        }

        String userId = userIdSupplier.get();

        if (userId == null || userId.trim().isEmpty()) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Please log in first.");
            return;
        }

        // Validate date editor input.
        try {
            startDateSpinner.commitEdit();
            endDateSpinner.commitEdit();
        } catch (java.text.ParseException e) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Invalid date format.");
            return;
        }

        LocalDate startDate = toLocalDate(
                (Date) startDateSpinner.getValue());

        LocalDate endDate = toLocalDate(
                (Date) endDateSpinner.getValue());

        creatingTrip = true;
        createButton.setEnabled(false);

        try {
            controller.execute(
                    userId,
                    destinationField.getText(),
                    startDate,
                    endDate
            );
        } catch (RuntimeException e) {
            creatingTrip = false;
            createButton.setEnabled(true);

            statusLabel.setForeground(Color.RED);
            statusLabel.setText(
                    "Unable to create trip. Please try again.");
        }
    }

    private LocalDate toLocalDate(Date date) {
        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::updateStatus);
        } else {
            updateStatus();
        }
    }

    private void updateStatus() {

        if (!creatingTrip) {
            return;
        }

        String error = viewModel.getError();
        String success = viewModel.getSuccessMessage();

        if (error != null && !error.isEmpty()) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText(error);

            creatingTrip = false;
            createButton.setEnabled(true);
            return;
        }

        if (success != null && !success.isEmpty()) {
            statusLabel.setForeground(
                    new Color(35, 125, 80));

            statusLabel.setText(success);

            creatingTrip = false;
            createButton.setEnabled(true);

            // Clear the form for the next trip.
            destinationField.setText("");

            Date today = new Date();
            startDateSpinner.setValue(today);
            endDateSpinner.setValue(today);

            // Automatically navigate after success.
            openMyTrips.run();
        }
    }
}
