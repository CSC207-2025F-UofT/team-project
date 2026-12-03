package interface_adapter.Poster;

import use_case.Poster.PosterInputBoundary;
import use_case.Poster.PosterInputData;

/**
 * Controller for the View Movie Poster Use Case.
 */
public class PosterController {
    private final PosterInputBoundary posterInteractor;

    public PosterController(PosterInputBoundary posterInteractor) {
        this.posterInteractor = posterInteractor;
    }

    /**
     * Triggers loading and displaying the poster for a given movie.
     * @param movieTitle the title of the movie
     * @param posterPath the full poster URL from Movie.getPosterPath()
     */
    public void execute(String movieTitle, String posterPath) {
        PosterInputData inputData = new PosterInputData(movieTitle, posterPath);
        posterInteractor.execute(inputData);
    }
}