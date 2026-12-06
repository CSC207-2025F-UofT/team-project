package view;

import interface_adapter.movie_details.MovieDetailsController;
import interface_adapter.recommendations.RecommendationsController;
import interface_adapter.recommendations.RecommendationsState;
import interface_adapter.recommendations.RecommendationsViewModel;
import interface_adapter.recommendations.RecommendationsViewModelListener;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/** The screen where the user asks for and sees movie recommendations. */
public class RecommendationsView extends JPanel implements RecommendationsViewModelListener {

  private final RecommendationsViewModel recommendationsViewModel;
  private RecommendationsController recommendationsController;

  private final JButton getRecommendationsButton = new JButton("Get recommendations");
  private final DefaultListModel<String> listModel = new DefaultListModel<>();
  private final JList<String> resultsList = new JList<>(listModel);
  private final JLabel messageLabel = new JLabel(" ");
  private List<Integer> shownMovieIds = new ArrayList<>();

  /**
   * Builds the view and starts listening to the view model.
   *
   * @param recommendationsViewModel the view model to show
   */
  public RecommendationsView(RecommendationsViewModel recommendationsViewModel) {
    this.recommendationsViewModel = recommendationsViewModel;
    this.recommendationsViewModel.addListener(this);

    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

    final JLabel title = new JLabel(RecommendationsViewModel.TITLE_LABEL);
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    title.setFont(new Font("Arial", Font.BOLD, 22));

    final JLabel description =
        new JLabel("Movies picked from the ones you rated 4 stars or higher.");
    description.setAlignmentX(Component.CENTER_ALIGNMENT);
    description.setFont(new Font("Arial", Font.PLAIN, 14));

    getRecommendationsButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    getRecommendationsButton.addActionListener(event -> loadRecommendations());

    messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    messageLabel.setFont(new Font("Arial", Font.PLAIN, 14));

    resultsList.setFont(new Font("Arial", Font.PLAIN, 14));
    final JScrollPane scrollPane = new JScrollPane(resultsList);
    scrollPane.setPreferredSize(new Dimension(520, 260));
    scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);

    add(title);
    add(description);
    add(Box.createRigidArea(new Dimension(0, 15)));
    add(getRecommendationsButton);
    add(Box.createRigidArea(new Dimension(0, 10)));
    add(messageLabel);
    add(Box.createRigidArea(new Dimension(0, 10)));
    add(scrollPane);
  }

  /**
   * Sets the controller the "Get recommendations" button uses.
   *
   * @param recommendationsController the controller
   */
  public void setRecommendationsController(RecommendationsController recommendationsController) {
    this.recommendationsController = recommendationsController;
  }

  /**
   * Adds a "View details" button that opens the selected recommendation's info page.
   *
   * @param controller loads the movie's details
   * @param showDetails switches to the details screen once they are loaded
   */
  public void connectMovieDetails(MovieDetailsController controller, Runnable showDetails) {
    final JButton detailsButton = new JButton("View details");
    detailsButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    detailsButton.setEnabled(false);
    resultsList.addListSelectionListener(
        event -> detailsButton.setEnabled(!resultsList.isSelectionEmpty()));
    detailsButton.addActionListener(
        event -> {
          final int index = resultsList.getSelectedIndex();
          if (index < 0 || index >= shownMovieIds.size()) {
            return;
          }
          final int movieId = shownMovieIds.get(index);
          detailsButton.setEnabled(false);
          new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
              controller.execute(movieId);
              return null;
            }

            @Override
            protected void done() {
              detailsButton.setEnabled(!resultsList.isSelectionEmpty());
              try {
                get();
                if (RecommendationsView.this.isShowing()) {
                  showDetails.run();
                }
              } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                showError("Loading movie details was interrupted.");
              } catch (ExecutionException exception) {
                showError("Could not load movie details.");
              }
            }
          }.execute();
        });
    add(Box.createRigidArea(new Dimension(0, 10)));
    add(detailsButton);
  }

  /** Runs the use case on a background thread, since it waits on TMDB. */
  private void loadRecommendations() {
    if (recommendationsController == null) {
      return;
    }
    getRecommendationsButton.setEnabled(false);
    messageLabel.setForeground(Color.DARK_GRAY);
    messageLabel.setText("Loading recommendations...");

    new SwingWorker<Void, Void>() {
      @Override
      protected Void doInBackground() {
        recommendationsController.execute();
        return null;
      }

      @Override
      protected void done() {
        getRecommendationsButton.setEnabled(true);
        try {
          // Rethrows anything the use case threw, so a crash is not left as "Loading...".
          get();
        } catch (InterruptedException exception) {
          Thread.currentThread().interrupt();
          showError("Loading recommendations was interrupted.");
        } catch (ExecutionException exception) {
          final Throwable cause = exception.getCause();
          final String detail = cause.getMessage() != null ? cause.getMessage() : cause.toString();
          showError("Something went wrong loading recommendations: " + detail);
        }
      }
    }.execute();
  }

  private void showError(String message) {
    messageLabel.setForeground(Color.RED);
    messageLabel.setText(message);
  }

  @Override
  public void stateChanged() {
    // The presenter may call this from the background thread; Swing must be updated on the EDT.
    SwingUtilities.invokeLater(
        () -> {
          final RecommendationsState state = recommendationsViewModel.getState();
          shownMovieIds = new ArrayList<>(state.getMovieIds());
          listModel.clear();
          for (String line : state.getRecommendations()) {
            listModel.addElement(line);
          }

          if (state.getErrorMessage() != null) {
            showError(state.getErrorMessage());
          } else {
            messageLabel.setForeground(Color.DARK_GRAY);
            messageLabel.setText(listModel.size() + " recommendations");
          }
        });
  }
}
