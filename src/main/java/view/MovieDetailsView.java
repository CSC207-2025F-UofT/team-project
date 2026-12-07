package view;

import interface_adapter.movie_details.MovieDetailsState;
import interface_adapter.movie_details.MovieDetailsViewModel;
import interface_adapter.movie_details.MovieDetailsViewModelListener;
import interface_adapter.watchlist.WatchlistController;
import interface_adapter.watchlist.WatchlistEntryState;
import interface_adapter.watchlist.WatchlistState;
import interface_adapter.watchlist.WatchlistViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/** Displays the selected movie and its watchlist status. */
public class MovieDetailsView extends JPanel implements MovieDetailsViewModelListener {
  private final MovieDetailsViewModel viewModel;
  private final JPanel content = new JPanel(new GridBagLayout());
  private final JLabel errorLabel = new JLabel();
  private final JLabel title = new JLabel();
  private final JLabel poster = new JLabel();
  private final JLabel metadata = new JLabel();
  private final JLabel director = new JLabel();
  private final JTextArea cast = new JTextArea();
  private final JLabel runtime = new JLabel();
  private final JTextArea overview = new JTextArea();
  private final JPanel summaryPanel = new JPanel(new BorderLayout(0, 6));
  private final JLabel watched = new JLabel();
  private final JLabel rating = new JLabel();
  private final JButton addToWatchlistButton = new JButton("Add to Watchlist");
  private final JLabel watchlistStatusLabel = new JLabel(" ");

  private WatchlistController watchlistController;
  private WatchlistViewModel watchlistViewModel;

  /**
   * Creates the details panel and subscribes it to movie selection updates.
   *
   * @param viewModel the model supplying the selected movie details
   */
  public MovieDetailsView(MovieDetailsViewModel viewModel) {
    super(new BorderLayout());
    this.viewModel = viewModel;
    viewModel.addListener(this);
    setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

    title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
    metadata.setFont(metadata.getFont().deriveFont(Font.PLAIN));
    cast.setEditable(false);
    cast.setOpaque(false);
    cast.setLineWrap(true);
    cast.setWrapStyleWord(true);
    cast.setForeground(director.getForeground());
    overview.setEditable(false);
    overview.setOpaque(false);
    overview.setBorder(BorderFactory.createEmptyBorder());
    overview.setLineWrap(true);
    overview.setWrapStyleWord(true);
    overview.setFont(metadata.getFont());
    overview.setForeground(director.getForeground());
    summaryPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
    summaryPanel.add(new JLabel("Overview"), BorderLayout.NORTH);
    summaryPanel.add(overview, BorderLayout.CENTER);

    GridBagConstraints header = new GridBagConstraints();
    header.gridx = 0;
    header.gridy = 0;
    header.gridwidth = 2;
    header.fill = GridBagConstraints.HORIZONTAL;
    content.add(title, header);
    header.gridy = 1;
    header.insets = new Insets(4, 0, 0, 0);
    runtime.setFont(metadata.getFont());
    content.add(runtime, header);
    header.gridy = 2;
    content.add(metadata, header);
    addDetailRow(3, "Director", director, 20);
    addDetailRow(4, "Cast", cast, 8);
    addDetailRow(5, "Watched", watched, 16);
    addDetailRow(6, "Your rating", rating, 8);

    final JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    addToWatchlistButton.setVisible(false);
    addToWatchlistButton.addActionListener(event -> handleAddToWatchlist());
    watchlistStatusLabel.setFont(metadata.getFont().deriveFont(Font.ITALIC));
    actionPanel.add(addToWatchlistButton);
    actionPanel.add(Box.createHorizontalStrut(12));
    actionPanel.add(watchlistStatusLabel);
    header.gridy = 7;
    header.insets = new Insets(16, 0, 0, 0);
    content.add(actionPanel, header);

    JPanel details = new JPanel(new BorderLayout(20, 0));
    poster.setVerticalAlignment(JLabel.TOP);
    details.add(poster, BorderLayout.WEST);
    JPanel info = new JPanel(new BorderLayout());
    info.add(content, BorderLayout.NORTH);
    info.add(errorLabel, BorderLayout.CENTER);
    details.add(info, BorderLayout.CENTER);
    add(details, BorderLayout.NORTH);
    add(summaryPanel, BorderLayout.CENTER);
    stateChanged();
  }

  /**
   * Connects this view to the watchlist controller and view model so users can add movies
   * directly from the details page and see live watchlist status updates.
   *
   * @param controller controller handling watchlist additions
   * @param watchlistModel view model supplying current watchlist entries
   */
  public void connectWatchlist(WatchlistController controller, WatchlistViewModel watchlistModel) {
    this.watchlistController = controller;
    this.watchlistViewModel = watchlistModel;
    addToWatchlistButton.setVisible(controller != null);
    if (watchlistModel != null) {
      watchlistModel.addListener(this::onWatchlistChanged);
    }
    refreshWatchlistSection(viewModel.getState(), false);
  }

  private void addDetailRow(int row, String label, JComponent value, int topGap) {
    GridBagConstraints cell = new GridBagConstraints();
    cell.gridx = 0;
    cell.gridy = row;
    cell.anchor = GridBagConstraints.NORTHWEST;
    cell.insets = new Insets(topGap, 0, 0, 16);
    content.add(new JLabel(label), cell);
    cell.gridx = 1;
    cell.weightx = 1;
    cell.fill = GridBagConstraints.HORIZONTAL;
    cell.insets = new Insets(topGap, 0, 0, 0);
    value.setFont(metadata.getFont());
    content.add(value, cell);
  }

  private void handleAddToWatchlist() {
    if (watchlistController == null) {
      return;
    }
    final MovieDetailsState state = viewModel.getState();
    if (state.getMovieId() <= 0) {
      return;
    }
    WatchlistEntryDialog.showAddDialog(this, state.getTitle(), state.getYear())
        .ifPresent(entry -> watchlistController.addToWatchlist(
            state.getMovieId(),
            state.getTitle(),
            state.getYear(),
            state.getGenres(),
            state.getDirector(),
            state.getOverview(),
            state.getPosterUrl(),
            state.getRuntimeMinutes(),
            entry.getRating(),
            entry.getReviewText(),
            entry.getDateWatched()));
  }

  private void onWatchlistChanged() {
    if (!SwingUtilities.isEventDispatchThread()) {
      SwingUtilities.invokeLater(this::onWatchlistChanged);
      return;
    }
    refreshWatchlistSection(viewModel.getState(), true);
  }

  private void refreshWatchlistSection(MovieDetailsState state, boolean showStatusMessage) {
    if (watchlistViewModel == null) {
      watched.setText(state.isWatched() ? "Yes" : "No");
      rating.setText(state.getRating() == null ? "Unrated" : state.getRating() + " / 5");
      return;
    }

    final WatchlistState watchlistState = watchlistViewModel.getState();
    WatchlistEntryState matchingEntry = null;
    if (state.getMovieId() > 0 && watchlistState.getEntries() != null) {
      for (WatchlistEntryState entry : watchlistState.getEntries()) {
        if (entry.getMovieId() == state.getMovieId()) {
          matchingEntry = entry;
          break;
        }
      }
    }

    if (matchingEntry != null) {
      final boolean isWatched = matchingEntry.getDateWatched() != null
          && !matchingEntry.getDateWatched().isBlank();
      watched.setText(isWatched ? "Yes" : "No");
      rating.setText(matchingEntry.getRating() + " / 5");
      addToWatchlistButton.setText("In Watchlist");
      addToWatchlistButton.setEnabled(false);
    } else {
      watched.setText("No");
      rating.setText("Unrated");
      addToWatchlistButton.setText("Add to Watchlist");
      addToWatchlistButton.setEnabled(state.getMovieId() > 0);
    }

    if (showStatusMessage) {
      final String error = watchlistState.getErrorMessage();
      final String success = watchlistState.getSuccessMessage();
      if (error != null && !error.isBlank()) {
        watchlistStatusLabel.setText(error);
        watchlistStatusLabel.setForeground(Color.RED);
      } else if (success != null && !success.isBlank() && matchingEntry != null) {
        watchlistStatusLabel.setText(success);
        watchlistStatusLabel.setForeground(new Color(0, 128, 0));
      } else {
        watchlistStatusLabel.setText(" ");
      }
    }
  }

  @Override
  public void stateChanged() {
    if (!SwingUtilities.isEventDispatchThread()) {
      SwingUtilities.invokeLater(this::stateChanged);
      return;
    }
    MovieDetailsState state = viewModel.getState();
    String error = state.getErrorMessage();
    boolean hasError = error != null && !error.isBlank();
    errorLabel.setText(error);
    errorLabel.setVisible(hasError);
    summaryPanel.setVisible(!hasError);
    content.setVisible(!hasError);
    poster.setIcon(null);
    poster.setVisible(false);
    watchlistStatusLabel.setText(" ");
    if (hasError) {
      return;
    }
    title.setText(state.getTitle());
    String year = state.getYear() == 0 ? "Year unknown" : String.valueOf(state.getYear());
    metadata.setText(state.getGenres().isEmpty()
        ? year : year + " · " + String.join(", ", state.getGenres()));
    director.setText(state.getDirector());
    int minutes = state.getRuntimeMinutes();
    runtime.setText(minutes > 0 ? minutes + " min" : "Runtime unknown");
    String summary = state.getOverview();
    overview.setText(summary.isBlank() ? "No overview available." : summary);
    overview.setCaretPosition(0);
    List<String> castNames = state.getCast();
    cast.setText(String.join(", ", castNames.subList(0, Math.min(5, castNames.size()))));
    refreshWatchlistSection(state, false);
    if (state.getPosterUrl() != null && !state.getPosterUrl().isBlank()) {
      loadPoster(state);
    }
  }

  private void loadPoster(MovieDetailsState movie) {
    new SwingWorker<ImageIcon, Void>() {
      @Override
      protected ImageIcon doInBackground() throws IOException {
        URLConnection connection = new URL(movie.getPosterUrl()).openConnection();
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        try (InputStream stream = connection.getInputStream()) {
          BufferedImage image = ImageIO.read(stream);
          if (image == null) {
            return null;
          }
          return new ImageIcon(image.getScaledInstance(140, -1, Image.SCALE_SMOOTH));
        }
      }

      @Override
      protected void done() {
        if (movie != viewModel.getState()) {
          return;
        }
        try {
          ImageIcon icon = get();
          poster.setIcon(icon);
          poster.setVisible(icon != null);
        } catch (InterruptedException exception) {
          Thread.currentThread().interrupt();
        } catch (ExecutionException exception) {
          // Keep showing the movie details if the poster cannot be loaded.
        }
      }
    }.execute();
  }
}
