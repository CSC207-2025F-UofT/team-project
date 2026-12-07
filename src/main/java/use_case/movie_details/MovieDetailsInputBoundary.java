package use_case.movie_details;

/** Accepts requests to display a movie's details. */
public interface MovieDetailsInputBoundary {
  void execute(MovieDetailsInputData inputData);
}
