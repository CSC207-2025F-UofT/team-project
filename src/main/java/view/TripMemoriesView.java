package view;

import entity.JournalEntry;
import entity.Trip;
import interface_adapter.trip_memories.ViewTripMemoriesViewModel;
import use_case.trip_memories.ViewTripMemoriesOutputData;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class TripMemoriesView extends JPanel
    implements PropertyChangeListener{
  private static final Color PURPLE = new Color(105, 91, 190);
  private static final Color BACKGROUND = new Color(248, 249, 253);

  private final ViewTripMemoriesViewModel viewModel;
  private final JPanel content = new JPanel();

  private Runnable goBack = () -> {};

  private final DateTimeFormatter formatter =
      DateTimeFormatter.ofPattern("MMM d, yyyy");

  public TripMemoriesView(
      ViewTripMemoriesViewModel viewModel) {

    this.viewModel = viewModel;
    viewModel.addPropertyChangeListener(this);

    setLayout(new BorderLayout());
    setBackground(BACKGROUND);

    JButton backButton = new JButton("Back to Timeline");

    backButton.addActionListener(e -> goBack.run());

    JPanel navigation = new JPanel(new BorderLayout());
    navigation.setBorder(new EmptyBorder(8, 20, 8, 20));
    navigation.setBackground(BACKGROUND);
    navigation.add(backButton, BorderLayout.WEST);

    add(navigation, BorderLayout.NORTH);

    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
    content.setBackground(BACKGROUND);
    content.setBorder(new EmptyBorder(22, 35, 25, 35));

    JScrollPane scrollPane = new JScrollPane(content);

    scrollPane.setBorder(null);
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);

    add(scrollPane, BorderLayout.CENTER);
  }

  public void setGoBack(Runnable goBack) {
    this.goBack = java.util.Objects.requireNonNull(goBack);
  }

  private JLabel label(
      String text, int size, boolean bold) {

    JLabel result = new JLabel(text);
    result.setFont(new Font("SansSerif",
        bold ? Font.BOLD : Font.PLAIN,
        size
    ));
    return result;
  }

  private void addSpacing(int height) {
    content.add(Box.createVerticalStrut(height));
  }

  private JPanel newCard() {
    JPanel card = new JPanel();
    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    card.setBackground(Color.WHITE);
    card.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(225, 228, 238)),
            new EmptyBorder(18, 20, 18, 20)
        )
    );
    card.setAlignmentX(Component.LEFT_ALIGNMENT);
    return card;
  }


  private JLabel loadPhoto(String photoPath) {
    Path path;

    try {
      path = Paths.get(photoPath);
    } catch (RuntimeException e) {
      return label("Photo unavailable", 12, false);
    }

    if (!Files.isRegularFile(path)) {
      return label("Photo unavailable", 12, false);
    }

    ImageIcon original = new ImageIcon(path.toString());

    if (original.getIconWidth() <= 0
        || original.getIconHeight() <= 0) {
      return label("Photo unavailable", 12, false);
    }

    int width = 240;
    int height = 155;

    // Maintain the photo's aspect ratio.
    double scale = Math.min(
        (double) width / original.getIconWidth(),
        (double) height / original.getIconHeight()
    );

    int scaledWidth = Math.max(
        1, (int) (original.getIconWidth() * scale));

    int scaledHeight = Math.max(
        1, (int) (original.getIconHeight() * scale));

    Image scaled = original.getImage()
        .getScaledInstance(
            scaledWidth,
            scaledHeight,
            Image.SCALE_SMOOTH
        );

    JLabel photoLabel = new JLabel(new ImageIcon(scaled));

    photoLabel.setBorder(new EmptyBorder(5, 0, 5, 8));

    return photoLabel;
  }


  private void render() {
    content.removeAll();

    if (!viewModel.getError().isEmpty()) {
      JLabel error = label(viewModel.getError(), 15, false);
      error.setForeground(Color.RED);
      content.add(error);
      finishRender();
      return;
    }

    ViewTripMemoriesOutputData data = viewModel.getData();

    if (data == null) {
      content.add(label(
          "Select a trip to view its details.",
          15, false));
      finishRender();
      return;
    }

    Trip trip = data.getTrip();

    boolean past = trip.getEndDate().isBefore(LocalDate.now());

    JLabel subtitle = label(
        past ? "TRAVEL MEMORY GALLERY"
            : "TRIP OVERVIEW",
        12, true);
    subtitle.setForeground(PURPLE);
    content.add(subtitle);

    addSpacing(8);

    JLabel title = label(
        trip.getDestination(), 28, true);
    title.setForeground(PURPLE);
    content.add(title);

    addSpacing(8);

    content.add(label(
        trip.getStartDate().format(formatter)
            + " - "
            + trip.getEndDate().format(formatter),
        14, false));

    addSpacing(22);

    JPanel summary = newCard();

    summary.add(label(
        past ? "Your travel memories"
            : "Your upcoming adventure",
        18, true));

    summary.add(Box.createVerticalStrut(10));

    summary.add(label(
        data.getEntryCount()
            + " journal entries  |  "
            + data.getPhotoCount()
            + " photos",
        14, false));

    summary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

    content.add(summary);

    addSpacing(22);

    if (data.getEntries().isEmpty()) {

      JPanel empty = newCard();
      empty.add(label(
          past
              ? "No memories saved for this trip yet."
              : "Your trip is ready. Start making memories!",
          15, false));

      empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

      content.add(empty);

    } else {

      content.add(label("Travel Journal",
          20, true));

      addSpacing(12);

      for (JournalEntry entry : data.getEntries()) {
        JPanel entryCard = newCard();

        JLabel date = label(
            entry.getDate().format(formatter),
            13, true);
        date.setForeground(PURPLE);
        entryCard.add(date);

        entryCard.add(Box.createVerticalStrut(12));

        JTextArea text = new JTextArea(entry.getText());

        text.setEditable(false);
        text.setOpaque(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setFont(new Font("SansSerif", Font.PLAIN, 14));
        text.setColumns(48);
        text.setBorder(null);
        entryCard.add(text);

        if (!entry.getPhotoPaths().isEmpty()) {
          entryCard.add(Box.createVerticalStrut(14));

          JPanel photoPanel = new JPanel(new FlowLayout(
              FlowLayout.LEFT, 8, 8));

          photoPanel.setOpaque(false);

          for (String photoPath : entry.getPhotoPaths()) {
            photoPanel.add(loadPhoto(photoPath));
          }

          entryCard.add(photoPanel);
        }

        entryCard.setMaximumSize(
            new Dimension(
                Integer.MAX_VALUE,
                entryCard.getPreferredSize().height
                    + 25
            ));

        content.add(entryCard);
        addSpacing(14);
      }
    }

    finishRender();
  }

  private void finishRender() {
    content.revalidate();
    content.repaint();
  }

  @Override
  public void propertyChange(
      PropertyChangeEvent event) {

    if (SwingUtilities.isEventDispatchThread()) {
      render();
    } else {
      SwingUtilities.invokeLater(this::render);
    }
  }
}
