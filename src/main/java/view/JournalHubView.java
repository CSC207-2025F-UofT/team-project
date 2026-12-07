package view;

import entity.Trip;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class JournalHubView extends JPanel {

  private static final Color PURPLE = new Color(105, 91, 190);
  private static final Color BACKGROUND = new Color(248, 249, 253);
  private static final Color TEXT = new Color(36, 42, 58);
  private static final Color MUTED = new Color(105, 112, 132);

  private final Supplier<List<Trip>> tripsSupplier;
  private final Consumer<String> openJournal;
  private final JPanel content = new JPanel();

  private final DateTimeFormatter dateFormat =
      DateTimeFormatter.ofPattern("MMM d, yyyy");

  public JournalHubView(
      Supplier<List<Trip>> tripsSupplier,
      Consumer<String> openJournal) {

    this.tripsSupplier = tripsSupplier;
    this.openJournal = openJournal;

    setLayout(new BorderLayout());
    setBackground(BACKGROUND);
    setBorder(new EmptyBorder(25, 35, 25, 35));

    JLabel title = new JLabel("Your Travel Journal");
    title.setFont(new Font("SansSerif", Font.BOLD, 28));
    title.setForeground(TEXT);

    JLabel subtitle = new JLabel(
        "Choose a journey to start writing your story.");
    subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
    subtitle.setForeground(MUTED);

    JPanel header = new JPanel();
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
    header.setOpaque(false);
    header.add(title);
    header.add(Box.createVerticalStrut(8));
    header.add(subtitle);

    add(header, BorderLayout.NORTH);

    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
    content.setBackground(BACKGROUND);

    JScrollPane scrollPane = new JScrollPane(content);
    scrollPane.setBorder(null);
    scrollPane.getViewport().setBackground(BACKGROUND);
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);

    add(scrollPane, BorderLayout.CENTER);
  }

  public void refreshTrips() {
    content.removeAll();

    List<Trip> trips = new ArrayList<>(tripsSupplier.get());

    trips.sort(Comparator.comparing(
        Trip::getStartDate,
        Comparator.nullsLast(
            Comparator.reverseOrder()
        )
    ));

    if (trips.isEmpty()) {
      JLabel empty = new JLabel(
          "No trips yet. Create a trip to start your journal.");
      empty.setForeground(MUTED);
      content.add(Box.createVerticalStrut(45));
      content.add(empty);
    } else {
      content.add(Box.createVerticalStrut(25));

      JLabel recent = sectionLabel("RECENT JOURNEY");
      content.add(recent);
      content.add(Box.createVerticalStrut(12));

      content.add(createTripCard(trips.get(0), true));
      content.add(Box.createVerticalStrut(28));

      if (trips.size() > 1) {
        content.add(sectionLabel("OTHER JOURNEYS"));
        content.add(Box.createVerticalStrut(12));

        for (int i = 1; i < trips.size(); i++) {
          content.add(createTripCard(trips.get(i), false));
          content.add(Box.createVerticalStrut(12));
        }
      }
    }

    content.revalidate();
    content.repaint();
  }

  private JLabel sectionLabel(String text) {
    JLabel label = new JLabel(text);
    label.setFont(new Font("SansSerif", Font.BOLD, 13));
    label.setForeground(PURPLE);
    label.setAlignmentX(Component.LEFT_ALIGNMENT);
    return label;
  }


  private JPanel createTripCard(Trip trip, boolean featured) {
    JPanel card = new JPanel(new BorderLayout(18, 12));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(228, 224, 241)),
        new EmptyBorder(20, 24, 20, 24)
    ));
    card.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel destination = new JLabel(trip.getDestination());
    destination.setFont(new Font(
        "SansSerif", Font.BOLD, featured ? 23 : 18));
    destination.setForeground(TEXT);

    JLabel dates = new JLabel(
        trip.getStartDate().format(dateFormat)
            + " - "
            + trip.getEndDate().format(dateFormat));
    dates.setForeground(MUTED);

    JPanel info = new JPanel();
    info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
    info.setOpaque(false);
    info.add(destination);
    info.add(Box.createVerticalStrut(8));
    info.add(dates);

    JButton writeButton = new JButton(
        featured ? "Write Journal  →" : "Open Journal  →");

    writeButton.addActionListener(
        e -> openJournal.accept(trip.getTripId()));

    if (featured) {
      RoamlyStyle.primary(writeButton);
      card.add(info, BorderLayout.CENTER);
      card.add(writeButton, BorderLayout.SOUTH);

      card.setMaximumSize(new Dimension(
          Integer.MAX_VALUE, 180));
    } else {
      writeButton.setForeground(PURPLE);
      writeButton.setFont(new Font(
          "SansSerif", Font.BOLD, 14));
      writeButton.setFocusPainted(false);

      card.add(info, BorderLayout.CENTER);
      card.add(writeButton, BorderLayout.EAST);

      card.setMaximumSize(new Dimension(
          Integer.MAX_VALUE, 110));
    }

    return card;
  }

}

