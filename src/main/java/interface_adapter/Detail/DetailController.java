package interface_adapter.Detail;

import use_case.Detail.DetailInputBoundary;
import use_case.Detail.DetailInputData;

/**
 * The controller for the Movie Detail Use Case.
 */
public class DetailController {

    /**
     * Interactor for the movie detail use case.
     */
    private final DetailInputBoundary movieDetailInteractor;

    /**
     * Constructs a DetailController with the given interactor.
     *
     * @param detailInputBoundary the movie detail interactor
     */
    public DetailController(final DetailInputBoundary detailInputBoundary) {
        this.movieDetailInteractor = detailInputBoundary;
    }

    /**
     * Executes the Movie Detail Use Case.
     *
     * @param movieID the ID of the movie to view details for
     */
    public void execute(final int movieID) {
        final DetailInputData movieDetailInputData =
                new DetailInputData(movieID);
        movieDetailInteractor.execute(movieDetailInputData);
    }
}
