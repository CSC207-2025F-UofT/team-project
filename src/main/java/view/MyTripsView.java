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
import java.time.format.DateTimeFormatter;
import java.util.function.Supplier;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.function.Consumer;

public class MyTripsView extends JPanel
        implements PropertyChangeListener {

    private static final Color PURPLE = new Color(105, 91, 190);
    private static final Color BACKGROUND = new Color(248, 249, 253);

    private final GetTripsController controller;
    private final DeleteTripController deleteController;
    private final UpdateTripController updateController;
    private final GetTripsViewModel viewModel;
    private final Supplier<String> userIdSupplier;
    private final Consumer<String> openPackingChecklist;
    private Consumer<String> openActivities = tripId -> {};
    private Consumer<String> openJournal = tripId -> {};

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

        JLabel title = new JLabel("My Trips");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshTrips());

        header.add(title, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        tripsPanel.setLayout(
                new BoxLayout(tripsPanel, BoxLayout.Y_AXIS));
        tripsPanel.setBackground(BACKGROUND);

        JScrollPane scrollPane = new JScrollPane(tripsPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        refreshTrips();
    }


    public void setOpenActivities(
            Consumer<String> openActivities) {

        this.openActivities =
                java.util.Objects.requireNonNull(openActivities);
    }

    public void setOpenJournal(
            Consumer<String> openJournal) {

        this.openJournal =
                java.util.Objects.requireNonNull(openJournal);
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

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::updateTrips);
        } else {
            updateTrips();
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
                JLabel emptyLabel = new JLabel(
                        "No trips yet. Create your first adventure!");
                emptyLabel.setForeground(Color.GRAY);
                tripsPanel.add(emptyLabel);

            } else {
                for (Trip trip : viewModel.getTrips()) {
                    tripsPanel.add(createTripCard(trip));
                    tripsPanel.add(Box.createVerticalStrut(12));
                }
            }
        }

        tripsPanel.revalidate();
        tripsPanel.repaint();
    }

    private JPanel createTripCard(Trip trip) {

        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 228, 238)),
                new EmptyBorder(18, 20, 18, 20)
        ));

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 90));

        JLabel destination = new JLabel(trip.getDestination());
        destination.setFont(
                new Font("SansSerif", Font.BOLD, 18));
        destination.setForeground(PURPLE);

        String dateText =
                trip.getStartDate().format(dateFormatter)
                        + " - "
                        + trip.getEndDate().format(dateFormatter);

        JLabel dates = new JLabel(dateText);
        dates.setForeground(Color.GRAY);

        JPanel information = new JPanel();
        information.setLayout(
                new BoxLayout(information, BoxLayout.Y_AXIS));
        information.setOpaque(false);

        information.add(destination);
        information.add(Box.createVerticalStrut(6));
        information.add(dates);

        card.add(information, BorderLayout.CENTER);

        JButton deleteButton = new JButton("Delete");
        deleteButton.setForeground(new Color(180, 50, 60));

        deleteButton.addActionListener(e -> deleteTrip(trip));

        JButton editButton = new JButton("Edit");
        editButton.addActionListener(e -> editTrip(trip));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);


        JButton packingButton = new JButton("Packing List");

        packingButton.addActionListener(e -> {
            openPackingChecklist.accept(trip.getTripId());
        });


        JButton activitiesButton = new JButton("Activities");

        activitiesButton.addActionListener(e -> {
            openActivities.accept(trip.getTripId());
        });

        JButton journalButton = new JButton("Journal");

        journalButton.addActionListener(e -> {
            openJournal.accept(trip.getTripId());
        });

        buttons.add(packingButton);
        buttons.add(activitiesButton);
        buttons.add(journalButton);
        buttons.add(editButton);
        buttons.add(deleteButton);


        card.add(buttons, BorderLayout.EAST);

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
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        deleteController.execute(trip.getTripId(), userId);

        if (viewModel.getError().isEmpty()) {

            refreshTrips();

            JOptionPane.showMessageDialog(
                    this,
                    "Trip deleted successfully!"
            );
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    viewModel.getError(),
                    "Delete Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void editTrip(Trip trip) {

        JTextField destinationField =
                new JTextField(trip.getDestination(), 20);

        Date startDate = Date.from(
                trip.getStartDate()
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
        );

        Date endDate = Date.from(
                trip.getEndDate()
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
        );

        JSpinner startSpinner =
                new JSpinner(new SpinnerDateModel(
                        startDate, null, null,
                        java.util.Calendar.DAY_OF_MONTH));

        JSpinner endSpinner =
                new JSpinner(new SpinnerDateModel(
                        endDate, null, null,
                        java.util.Calendar.DAY_OF_MONTH));

        startSpinner.setEditor(
                new JSpinner.DateEditor(startSpinner, "yyyy-MM-dd"));

        endSpinner.setEditor(
                new JSpinner.DateEditor(endSpinner, "yyyy-MM-dd"));

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));

        form.add(new JLabel("Destination:"));
        form.add(destinationField);

        form.add(new JLabel("Start Date:"));
        form.add(startSpinner);

        form.add(new JLabel("End Date:"));
        form.add(endSpinner);

        int choice = JOptionPane.showConfirmDialog(
                this,
                form,
                "Edit Trip",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String userId = userIdSupplier.get();

        if (userId == null || userId.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please log in first.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        LocalDate newStartDate = ((Date) startSpinner.getValue())
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        LocalDate newEndDate = ((Date) endSpinner.getValue())
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        updateController.execute(
                trip.getTripId(),
                userId,
                destinationField.getText(),
                newStartDate,
                newEndDate
        );

        if (!viewModel.getError().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    viewModel.getError(),
                    "Update Failed",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        refreshTrips();

        JOptionPane.showMessageDialog(
                this,
                "Trip updated successfully!"
        );
    }


}
