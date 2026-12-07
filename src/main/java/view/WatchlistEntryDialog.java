package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/** Reusable modal form dialog for entering initial watchlist review details. */
public final class WatchlistEntryDialog {

  private WatchlistEntryDialog() {}

  /**
   * Displays a modal form prompting the user for rating, date watched, and optional review text.
   *
   * @param parent parent component for positioning the dialog
   * @param movieTitle title of the movie being added
   * @return validated entry input, or empty if the user cancels
   */
  public static Optional<EntryInput> showAddDialog(Component parent, String movieTitle) {
    return showAddDialog(parent, movieTitle, 0);
  }

  /**
   * Displays a modal form prompting the user for rating, date watched, and optional review text.
   * Keeps prompting if invalid details are entered; returns empty if cancelled so no entry is made.
   *
   * @param parent parent component for positioning the dialog
   * @param movieTitle title of the movie being added
   * @param releaseYear the movie's release year, or 0 if unknown
   * @return validated entry input, or empty if the user cancels
   */
  public static Optional<EntryInput> showAddDialog(
      Component parent, String movieTitle, int releaseYear) {
    final JTextField ratingField = new JTextField(5);
    final JTextField dateField = new JTextField(10);
    final JTextArea reviewArea = new JTextArea(4, 20);
    reviewArea.setLineWrap(true);
    reviewArea.setWrapStyleWord(true);

    final JPanel dialogPanel = new JPanel(new BorderLayout(5, 5));
    final JPanel fieldsPanel = new JPanel(new GridLayout(2, 2, 5, 5));
    fieldsPanel.add(new JLabel("Rating (0.0 - 5.0):"));
    fieldsPanel.add(ratingField);
    fieldsPanel.add(new JLabel("Date Watched (YYYY-MM-DD):"));
    fieldsPanel.add(dateField);

    dialogPanel.add(fieldsPanel, BorderLayout.NORTH);
    dialogPanel.add(new JLabel("Review (optional):"), BorderLayout.CENTER);
    dialogPanel.add(new JScrollPane(reviewArea), BorderLayout.SOUTH);

    final String title = (movieTitle == null || movieTitle.isBlank())
        ? "Add to Watchlist"
        : "Add to Watchlist: " + movieTitle;

    while (true) {
      final int result = JOptionPane.showConfirmDialog(
          parent,
          dialogPanel,
          title,
          JOptionPane.OK_CANCEL_OPTION,
          JOptionPane.PLAIN_MESSAGE);
      if (result != JOptionPane.OK_OPTION) {
        return Optional.empty();
      }

      final String ratingText = ratingField.getText().trim();
      final double rating;
      try {
        rating = Double.parseDouble(ratingText);
      } catch (NumberFormatException ex) {
        showError(parent, "Rating must be a valid number between 0.0 and 5.0.");
        continue;
      }

      if (Double.isNaN(rating) || rating < 0.0 || rating > 5.0) {
        showError(parent, "Rating must be between 0.0 and 5.0.");
        continue;
      }

      final String dateText = dateField.getText().trim();
      if (dateText.isEmpty()) {
        showError(parent, "Date watched is required (YYYY-MM-DD).");
        continue;
      }

      final LocalDate parsedDate;
      try {
        parsedDate = LocalDate.parse(dateText);
      } catch (DateTimeParseException ex) {
        showError(parent, "Invalid date format. Use YYYY-MM-DD.");
        continue;
      }

      if (releaseYear > 0 && parsedDate.getYear() < releaseYear) {
        showError(
            parent, "Date watched cannot be before the release year (" + releaseYear + ").");
        continue;
      }

      return Optional.of(new EntryInput(rating, reviewArea.getText().trim(), dateText));
    }
  }

  private static void showError(Component parent, String message) {
    JOptionPane.showMessageDialog(parent, message, "Input Error", JOptionPane.ERROR_MESSAGE);
  }

  /** Validated initial values entered by the user in the add-to-watchlist dialog. */
  public static final class EntryInput {
    private final double rating;
    private final String reviewText;
    private final String dateWatched;

    /**
     * Creates a validated entry input holder.
     *
     * @param rating the user's rating between 0.0 and 5.0
     * @param reviewText optional user review text
     * @param dateWatched the date watched in YYYY-MM-DD format
     */
    public EntryInput(double rating, String reviewText, String dateWatched) {
      this.rating = rating;
      this.reviewText = reviewText;
      this.dateWatched = dateWatched;
    }

    public double getRating() {
      return rating;
    }

    public String getReviewText() {
      return reviewText;
    }

    public String getDateWatched() {
      return dateWatched;
    }
  }
}
