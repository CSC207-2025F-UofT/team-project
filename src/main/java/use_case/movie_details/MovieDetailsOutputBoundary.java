package use_case.movie_details;

/** Presents the result of a movie details request. */
public interface MovieDetailsOutputBoundary {
  void prepareSuccessView(MovieDetailsOutputData outputData);

  void prepareFailView(String errorMessage);
}
