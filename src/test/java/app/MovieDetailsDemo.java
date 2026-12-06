package app;

import interface_adapter.movie_details.MovieDetailsState;
import interface_adapter.movie_details.MovieDetailsViewModel;
import view.MovieDetailsView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.util.List;

/** Standalone movie details preview using sample data. */
public final class MovieDetailsDemo {
    private MovieDetailsDemo() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MovieDetailsViewModel viewModel = new MovieDetailsViewModel();
            viewModel.setState(createSampleState());
            JFrame demo = new JFrame("Movie Details");
            demo.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            demo.setContentPane(new MovieDetailsView(viewModel));
            demo.pack();
            demo.setLocationRelativeTo(null);
            demo.setVisible(true);
        });
    }

    public static MovieDetailsState createSampleState() {
        MovieDetailsState sample = new MovieDetailsState();
        sample.setTitle("The Last Lighthouse");
        sample.setYear(2024);
        sample.setGenres(List.of("Drama"));
        sample.setDirector("Jamie Chen");
        sample.setCast(List.of("Alex Rivera"));
        sample.setWatched(true);
        sample.setRating(4.0);
        return sample;
    }
}
