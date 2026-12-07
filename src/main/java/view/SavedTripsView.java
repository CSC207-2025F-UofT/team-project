package view;

import entity.Trip;
import interface_adapter.trip_memories.ViewSavedTripsController;
import interface_adapter.trip_memories.ViewSavedTripsViewModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class SavedTripsView extends JPanel
    implements PropertyChangeListener {

  private static final Color PURPLE = new Color(105, 91, 190);
  private static final Color BACKGROUND = new Color(248, 249, 253);

  private final ViewSavedTripsController controller;
  private final ViewSavedTripsViewModel viewModel;
  private final Supplier<String> userIdSupplier;
  private Consumer<Trip> openTripDetails = trip -> {};
  private final JPanel tripsPanel = new JPanel();
  private final JLabel statusLabel = new JLabel(" ");
  private final JToggleButton upcomingButton = new JToggleButton("Upcoming");
  private final JToggleButton pastButton = new JToggleButton("Past Trips");
  private boolean showingPast = true;
  private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy");

  public SavedTripsView(
      ViewSavedTripsController controller,
      ViewSavedTripsViewModel viewModel,
      Supplier<String> userIdSupplier) {

    this.controller = controller;
    this.viewModel = viewModel;
    this.userIdSupplier = userIdSupplier;

    viewModel.addPropertyChangeListener(this);

    setLayout(new BorderLayout(0, 18));
    setBackground(BACKGROUND);
    setBorder(new EmptyBorder(25, 30, 25, 30));

    JPanel header = new JPanel(new BorderLayout(10, 10));
    header.setOpaque(false);

    JPanel titlePanel = new JPanel();
    titlePanel.setOpaque(false);
    titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

    JLabel title = new JLabel("My Travel Memories");
    title.setFont(new Font("SansSerif", Font.BOLD, 26));
    title.setForeground(PURPLE);

    JLabel subtitle = new JLabel("Every journey tells a story.");
    subtitle.setForeground(Color.GRAY);

    titlePanel.add(title);
    titlePanel.add(Box.createVerticalStrut(5));
    titlePanel.add(subtitle);

    JButton refreshButton = new JButton("Refresh");
    refreshButton.addActionListener(e -> refreshTrips());

    header.add(titlePanel, BorderLayout.CENTER);
    header.add(refreshButton, BorderLayout.EAST);

    JPanel tabs = new JPanel(new GridLayout(1, 2, 10, 0));
    tabs.setOpaque(false);

    ButtonGroup group = new ButtonGroup();
    group.add(upcomingButton);
    group.add(pastButton);

    pastButton.setSelected(true);
    updateTabStyle();

    upcomingButton.addActionListener(e -> {
      showingPast = false;
      updateTabStyle();
      renderTrips();
    });

    pastButton.addActionListener(e -> {
      showingPast = true;
      updateTabStyle();
      renderTrips();
    });

    tabs.add(upcomingButton);
    tabs.add(pastButton);

    JPanel topPanel = new JPanel(new BorderLayout(0, 20));
    topPanel.setOpaque(false);
    topPanel.add(header, BorderLayout.NORTH);
    topPanel.add(tabs, BorderLayout.SOUTH);

    add(topPanel, BorderLayout.NORTH);

    tripsPanel.setLayout(new BoxLayout(tripsPanel, BoxLayout.Y_AXIS));
    tripsPanel.setBackground(BACKGROUND);

    JScrollPane scrollPane = new JScrollPane(tripsPanel);
    scrollPane.setBorder(null);
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);

    add(scrollPane, BorderLayout.CENTER);
    statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
    add(statusLabel, BorderLayout.SOUTH);
  }

  // Will connect to Trip Overview / Memory Gallery later.
  public void setOpenTripDetails(
      Consumer<Trip> callback) {
    this.openTripDetails = java.util.Objects.requireNonNull(callback);
  }

  public void refreshTrips() {
    String userId = userIdSupplier.get();

    if (userId == null || userId.trim().isEmpty()) {
      viewModel.setError("Please log in first.");
      return;
    }
    controller.execute(userId);
  }


  private void updateTabStyle() {
    styleTabButton(upcomingButton, !showingPast);
    styleTabButton(pastButton, showingPast);
  }

  private void styleTabButton(
      JToggleButton button, boolean selected) {

    // Use consistent styling on macOS and Windows.
    button.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI());
    button.setOpaque(true);
    button.setContentAreaFilled(true);
    button.setFocusPainted(false);
    button.setBorderPainted(true);
    button.setBackground(selected ? PURPLE : Color.WHITE);
    button.setForeground(selected ? Color.WHITE : PURPLE);
    button.setFont(new Font("SansSerif", Font.BOLD, 14));
    button.setBorder(
        BorderFactory.createLineBorder(
            selected ? PURPLE
                : new Color(220, 220, 230),
            1));
    button.repaint();
  }


  private void renderTrips() {
    tripsPanel.removeAll();

    if (!viewModel.getError().isEmpty()) {
      statusLabel.setForeground(Color.RED);
      statusLabel.setText(viewModel.getError());
      tripsPanel.revalidate();
      tripsPanel.repaint();
      return;
    }

    statusLabel.setText(" ");

    List<Trip> trips = showingPast
        ? viewModel.getPastTrips()
        : viewModel.getUpcomingTrips();

    if (trips.isEmpty()) {
      JLabel empty = new JLabel(
          showingPast ? "No past trips yet." : "No upcoming trips yet.");

      empty.setForeground(Color.GRAY);
      tripsPanel.add(empty);
    } else {
      for (Trip trip : trips) {
        tripsPanel.add(createTripCard(trip));
        tripsPanel.add(Box.createVerticalStrut(14));
      }
    }
    tripsPanel.revalidate();
    tripsPanel.repaint();
  }

  private JPanel createTripCard(Trip trip) {

    JPanel card = new JPanel(new BorderLayout(15, 10));
    card.setBackground(Color.WHITE);

    card.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(225, 228, 238)),
            new EmptyBorder(16, 18, 16, 18)));

    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 116));

    // Timeline marker on the left.
    JLabel marker = new JLabel("\u25CF");
    marker.setForeground(PURPLE);
    marker.setFont(new Font("SansSerif", Font.BOLD, 24));

    JPanel information = new JPanel();
    information.setOpaque(false);
    information.setLayout(new BoxLayout(information, BoxLayout.Y_AXIS));

    JLabel monthLabel = new JLabel(
        trip.getStartDate().getMonth().name()
            + " " + trip.getStartDate().getYear());
    monthLabel.setForeground(Color.GRAY);
    monthLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));

    JLabel destinationLabel = new JLabel(trip.getDestination());
    destinationLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
    destinationLabel.setForeground(PURPLE);

    JLabel datesLabel = new JLabel(
        trip.getStartDate().format(dateFormatter)
            + " - "
            + trip.getEndDate().format(dateFormatter));
    datesLabel.setForeground(Color.GRAY);

    information.add(monthLabel);
    information.add(Box.createVerticalStrut(5));
    information.add(destinationLabel);
    information.add(Box.createVerticalStrut(5));
    information.add(datesLabel);

    JButton detailsButton = new JButton(
        showingPast ? "View Memories" : "Trip Overview");

    detailsButton.addActionListener(e -> openTripDetails.accept(trip));

    card.add(marker, BorderLayout.WEST);
    card.add(information, BorderLayout.CENTER);
    card.add(detailsButton, BorderLayout.EAST);

    return card;
  }

  @Override
  public void propertyChange(PropertyChangeEvent event) {
    if (SwingUtilities.isEventDispatchThread()) {
      renderTrips();
    } else {
      SwingUtilities.invokeLater(this::renderTrips);
    }
  }
}
