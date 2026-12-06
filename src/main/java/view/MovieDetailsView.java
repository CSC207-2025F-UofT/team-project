package view;

import interface_adapter.movie_details.MovieDetailsState;
import interface_adapter.movie_details.MovieDetailsViewModel;
import interface_adapter.movie_details.MovieDetailsViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Font;

public class MovieDetailsView extends JPanel implements MovieDetailsViewModelListener {
    private final MovieDetailsViewModel viewModel;
    private final JPanel content = new JPanel(new BorderLayout(20, 0));
    private final JLabel errorLabel = new JLabel();
    private final JLabel title = new JLabel();
    private final JLabel year = new JLabel();
    private final JLabel genres = new JLabel();
    private final JLabel director = new JLabel();
    private final JLabel cast = new JLabel();
    private final JLabel watched = new JLabel();
    private final JLabel rating = new JLabel();

    public MovieDetailsView(MovieDetailsViewModel viewModel) {
        super(new BorderLayout());
        this.viewModel = viewModel;
        viewModel.addListener(this);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        content.add(new JLabel("Poster unavailable"), BorderLayout.WEST);

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        details.add(title);
        details.add(year);
        details.add(genres);
        details.add(director);
        details.add(cast);
        details.add(watched);
        details.add(rating);
        content.add(details, BorderLayout.CENTER);
        add(content, BorderLayout.NORTH);
        add(errorLabel, BorderLayout.CENTER);
        stateChanged();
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
        content.setVisible(!hasError);
        if (hasError) {
            return;
        }
        title.setText(state.getTitle());
        year.setText("Year: " + (state.getYear() == 0 ? "Unknown" : state.getYear()));
        genres.setText("Genres: " + String.join(", ", state.getGenres()));
        director.setText("Director: " + state.getDirector());
        cast.setText("Cast: " + String.join(", ", state.getCast()));
        watched.setText("Watched: " + (state.isWatched() ? "Yes" : "No"));
        rating.setText("Your rating: " + (state.getRating() == null ? "Unrated" : state.getRating()));
    }
}
