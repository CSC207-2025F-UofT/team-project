package interface_adapter.movie_details;

import use_case.movie_details.MovieDetailsInputBoundary;
import use_case.movie_details.MovieDetailsInputData;

/** Requests details for the selected movie. */
public class MovieDetailsController {
  private final MovieDetailsInputBoundary movieDetailsUseCase;

  public MovieDetailsController(MovieDetailsInputBoundary movieDetailsUseCase) {
    this.movieDetailsUseCase = movieDetailsUseCase;
  }

  public void execute(int movieId) {
    movieDetailsUseCase.execute(new MovieDetailsInputData(movieId));
  }
}
