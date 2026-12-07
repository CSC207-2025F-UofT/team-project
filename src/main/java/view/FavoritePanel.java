package view;

import interface_adapter.Favorite.FavoriteController;
import interface_adapter.Favorite.FavoriteViewModel;
import interface_adapter.Favorite.FavoriteViewModelListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import java.util.function.Supplier;

/** The add-to-favourites action for the currently displayed movie. */
public final class FavoritePanel extends JPanel {
    /** Submits the selected movie for the current account. */
    private final JButton addButton = new JButton("Add to Favorites");
    /** Displays the presenter’s most recent message. */
    private final JLabel feedback = new JLabel(" ");
    /** Source of add-to-favorites state changes. */
    private final FavoriteViewModel viewModel;
    /** Copies the updated message into the feedback label. */
    private final FavoriteViewModelListener listener =
            state -> feedback.setText(state.getMessage());
    /** Selected TMDB ID; zero means there is no selection. */
    private int movieId;

    /**
     * Creates controls for adding the currently selected movie.
     *
     * @param controller controller for the actions available in this view
     * @param feedbackModel model that publishes add-to-favorites feedback
     * @param currentUsername supplier of the username at click time
     */
    public FavoritePanel(final FavoriteController controller,
            final FavoriteViewModel feedbackModel,
            final Supplier<String> currentUsername) {
        super(new FlowLayout(FlowLayout.LEADING));
        this.viewModel = feedbackModel;
        add(addButton);
        add(feedback);
        setMovieId(0);
        addButton.addActionListener(event
                -> controller.addFavorite(currentUsername.get(), movieId));
    }

    /**
     * Selects the movie and enables adding when its ID is positive.
     *
     * @param selectedId TMDB identifier of the selected movie
     */
    public void setMovieId(final int selectedId) {
        this.movieId = selectedId;
        addButton.setEnabled(selectedId > 0);
        feedback.setText(" ");
    }

    /** {@inheritDoc} */
    @Override
    public void addNotify() {
        super.addNotify();
        viewModel.addListener(listener);
    }

    /** {@inheritDoc} */
    @Override
    public void removeNotify() {
        viewModel.removeListener(listener);
        super.removeNotify();
    }
}
