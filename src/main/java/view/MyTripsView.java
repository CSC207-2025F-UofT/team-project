package view;

import entity.Trip;
import interface_adapter.trip_management.DeleteTripController;
import interface_adapter.trip_management.GetTripsController;
import interface_adapter.trip_management.GetTripsViewModel;
import interface_adapter.trip_management.UpdateTripController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class MyTripsView extends JPanel
        implements PropertyChangeListener {

    private static final Color PURPLE = new Color(105, 91, 190);
    private static final Color BACKGROUND = new Color(248, 249, 253);

    private final GetTripsController controller;
    private final DeleteTripController deleteController;
    private final UpdateTripController updateController;
    private final GetTripsViewModel viewModel;
    private final Supplier<String> userIdSupplier;
    private Consumer<String> openPackingChecklist;

    private Consumer<Trip> openActivities = trip -> {};
    private Consumer<Trip> openJournal = trip -> {};
    private Runnable openCreateTrip = () -> {};

    private final JButton newTripButton =
            new JButton("New trip");

    private final JPanel tripsPanel = new JPanel();
    private final JLabel statusLabel = new JLabel(" ");

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("MMM d, yyyy");

    public MyTripsView(
            GetTripsController controller,
            DeleteTripController deleteController,
            UpdateTripController updateController,
            GetTripsViewModel viewModel,
            Supplier<String> userIdSupplier,
            Consumer<String> openPackingChecklist) {

        this.controller = controller;
        this.deleteController = deleteController;
        this.updateController = updateController;
        this.viewModel = viewModel;
        this.userIdSupplier = userIdSupplier;
        this.openPackingChecklist = openPackingChecklist;

        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(0, 15));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = RoamlyStyle.heading("My Trips", 26);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshTrips());

        JPanel headerActions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headerActions.setOpaque(false);
        headerActions.add(refreshButton);

        RoamlyStyle.primary(newTripButton);
        newTripButton.setVisible(false);
        newTripButton.addActionListener(
                e -> openCreateTrip.run());

        headerActions.add(newTripButton);
        header.add(title, BorderLayout.WEST);
        header.add(headerActions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        tripsPanel.setLayout(
                new BoxLayout(tripsPanel, BoxLayout.Y_AXIS));
        tripsPanel.setBackground(BACKGROUND);

        JScrollPane scrollPane = new JScrollPane(tripsPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        statusLabel.setHorizontalAlignment(
                SwingConstants.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    public void setOpenCreateTrip(Runnable callback) {
        this.openCreateTrip =
                java.util.Objects.requireNonNull(callback);
        newTripButton.setVisible(true);
    }

    public void setOpenPackingChecklist(Consumer<String> callback) {
        this.openPackingChecklist =
                java.util.Objects.requireNonNull(callback);
    }

    public void setOpenActivities(Consumer<Trip> callback) {
        this.openActivities =
                java.util.Objects.requireNonNull(callback);
    }

    public void setOpenJournal(Consumer<Trip> callback) {
        this.openJournal =
                java.util.Objects.requireNonNull(callback);
    }

    public void showNotice(String message) {
        if (viewModel.getError().isEmpty()) {
            statusLabel.setForeground(RoamlyStyle.SUCCESS);
            statusLabel.setText(message);
        }
    }

    public void clearNotice() {
        statusLabel.setText(" ");
    }

    public void refreshTrips() {
        String userId = userIdSupplier.get();

        if (userId == null || userId.trim().isEmpty()) {
            tripsPanel.removeAll();
            tripsPanel.revalidate();
            tripsPanel.repaint();
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Please log in first.");
            return;
        }

        controller.execute(userId);
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if (SwingUtilities.isEventDispatchThread()) {
            updateTrips();
        } else {
            SwingUtilities.invokeLater(this::updateTrips);
        }
    }

    private void updateTrips() {
        tripsPanel.removeAll();

        if (!viewModel.getError().isEmpty()) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText(viewModel.getError());

        } else {
            statusLabel.setText(" ");

            if (viewModel.getTrips().isEmpty()) {
                JPanel emptyCard = RoamlyStyle.surface(
                        new BorderLayout(0, 6), 20);

                emptyCard.add(
                        RoamlyStyle.heading("No trips yet", 18),
                        BorderLayout.NORTH);

                JLabel hint = new JLabel(
                        "Use New trip to add a destination and travel dates.");
                hint.setForeground(RoamlyStyle.MUTED);
                emptyCard.add(hint, BorderLayout.CENTER);

                emptyCard.setMaximumSize(
                        new Dimension(Integer.MAX_VALUE,
                                emptyCard.getPreferredSize().height));
                tripsPanel.add(emptyCard);

            } else {
                for (Trip trip : viewModel.getTrips()) {
                    tripsPanel.add(createTripCard(trip));
                    tripsPanel.add(
                            Box.createVerticalStrut(12));
                }
            }
        }

        tripsPanel.revalidate();
        tripsPanel.repaint();
    }

    private JPanel createTripCard(Trip trip) {
        JPanel card = RoamlyStyle.surface(
                new BorderLayout(0, 10), 16);

        JLabel destination =
                new JLabel(trip.getDestination());
        destination.setFont(
                new Font("SansSerif", Font.BOLD, 18));
        destination.setForeground(PURPLE);

        JLabel dates = new JLabel(
                trip.getStartDate().format(dateFormatter)
                        + " - "
                        + trip.getEndDate().format(dateFormatter));
        dates.setForeground(RoamlyStyle.MUTED);

        JPanel information = new JPanel();
        information.setLayout(
                new BoxLayout(information, BoxLayout.Y_AXIS));
        information.setOpaque(false);

        information.add(destination);
        information.add(Box.createVerticalStrut(6));
        information.add(dates);

        card.add(information, BorderLayout.NORTH);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);

        JButton packingButton = new JButton("Packing List");
        packingButton.addActionListener(
                e -> openPackingChecklist.accept(
                        trip.getTripId()));

        JButton activitiesButton = new JButton("Activities");
        activitiesButton.addActionListener(
                e -> openActivities.accept(trip));

        JButton journalButton = new JButton("Journal");
        journalButton.addActionListener(
                e -> openJournal.accept(trip));

        JButton editButton = new JButton("Edit");
        editButton.addActionListener(e -> editTrip(trip));

        JButton deleteButton = new JButton("Delete");
        deleteButton.setForeground(new Color(180, 50, 60));
        deleteButton.addActionListener(e -> deleteTrip(trip));

        buttons.add(packingButton);
        buttons.add(activitiesButton);
        buttons.add(journalButton);
        buttons.add(editButton);
        buttons.add(deleteButton);

        card.add(buttons, BorderLayout.SOUTH);
        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE,
                        card.getPreferredSize().height));

        return card;
    }

    private void deleteTrip(Trip trip) {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete the trip to "
                        + trip.getDestination() + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String userId = userIdSupplier.get();

        if (userId == null || userId.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please log in first.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        deleteController.execute(trip.getTripId(), userId);

        if (viewModel.getError().isEmpty()) {
            refreshTrips();
            showNotice("Trip deleted.");
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    viewModel.getError(),
                    "Delete Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editTrip(Trip trip) {

        JTextField destinationField =
                new JTextField(trip.getDestination(), 20);

        Date startDate = Date.from(
                trip.getStartDate()
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant());

        Date endDate = Date.from(
                trip.getEndDate()
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant());

        JSpinner startSpinner = new JSpinner(
                new SpinnerDateModel(
                        startDate, null, null,
                        java.util.Calendar.DAY_OF_MONTH));

        JSpinner endSpinner = new JSpinner(
                new SpinnerDateModel(
                        endDate, null, null,
                        java.util.Calendar.DAY_OF_MONTH));

        startSpinner.setEditor(
                new JSpinner.DateEditor(
                        startSpinner, "yyyy-MM-dd"));

        endSpinner.setEditor(
                new JSpinner.DateEditor(
                        endSpinner, "yyyy-MM-dd"));

        boolean confirmed = RoamlyFormDialog.show(
                this,
                "Edit Trip",
                "Update your trip details.",
                "Save Changes",
                new String[] {
                        "Destination",
                        "Start Date",
                        "End Date"
                },
                new JComponent[] {
                        destinationField,
                        startSpinner,
                        endSpinner
                },
                () -> {
                    if (destinationField.getText().trim().isEmpty()) {
                        return "Please enter a destination.";
                    }

                    try {
                        startSpinner.commitEdit();
                        endSpinner.commitEdit();
                    } catch (java.text.ParseException e) {
                        return "Enter dates in yyyy-MM-dd format.";
                    }

                    LocalDate start = toLocalDate(
                            (Date) startSpinner.getValue());

                    LocalDate end = toLocalDate(
                            (Date) endSpinner.getValue());

                    if (end.isBefore(start)) {
                        return "End Date cannot be before Start Date.";
                    }

                    return null;
                }
        );

        if (!confirmed) {
            return;
        }

        String userId = userIdSupplier.get();

        if (userId == null || userId.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please log in first.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate newStartDate = toLocalDate(
                (Date) startSpinner.getValue());

        LocalDate newEndDate = toLocalDate(
                (Date) endSpinner.getValue());

        updateController.execute(
                trip.getTripId(),
                userId,
                destinationField.getText().trim(),
                newStartDate,
                newEndDate
        );

        if (!viewModel.getError().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    viewModel.getError(),
                    "Update Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        refreshTrips();
        showNotice("Trip updated.");
    }

    private static LocalDate toLocalDate(Date date) {
        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }
}
