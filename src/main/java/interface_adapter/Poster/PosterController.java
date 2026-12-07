package interface_adapter.Poster;

import use_case.Poster.PosterInputBoundary;
import use_case.Poster.PosterInputData;

/**
 * Controller for the View Movie Poster Use Case.
 */
public final class PosterController {

  /** The interactor handling the movie poster use case logic. */
  private final PosterInputBoundary posterInteractor;

  /**
   * Constructs a PosterController with the given interactor.
   *
   * @param interactor the input boundary interactor for movie posters
   */
  public PosterController(final PosterInputBoundary interactor) {
    this.posterInteractor = interactor;
  }

  /**
   * Triggers loading and displaying the poster for a given movie.
   *
   * @param movieTitle the title of the movie
   * @param posterPath the full poster URL from Movie.getPosterPath()
   */
  public void execute(final String movieTitle, final String posterPath) {
    PosterInputData inputData =
        new PosterInputData(movieTitle, posterPath);
    posterInteractor.execute(inputData);
  }
}
