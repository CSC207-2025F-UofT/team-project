package interface_adapter.Detail;

import use_case.Detail.DetailInputBoundary;
import use_case.Detail.DetailInputData;

/**
 * The controller for the Movie Detail Use Case.
 */
public class DetailController {

    private final DetailInputBoundary movieDetailInteractor;

    public DetailController(DetailInputBoundary movieDetailInteractor) {
        this.movieDetailInteractor = movieDetailInteractor;
    }

    /**
     * Executes the Movie Detail Use Case.
     *
     * @param movieID the ID of the movie to view details for
     */
    public void execute(int movieID) {
        final DetailInputData movieDetailInputData = new DetailInputData(movieID);
        movieDetailInteractor.execute(movieDetailInputData);
    }
}