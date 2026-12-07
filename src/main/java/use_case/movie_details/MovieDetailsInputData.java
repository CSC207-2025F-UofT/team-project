package use_case.movie_details;

/** Identifies the movie selected for display. */
public class MovieDetailsInputData {
  private final int movieId;

  public MovieDetailsInputData(int movieId) {
    this.movieId = movieId;
  }

  public int getMovieId() {
    return movieId;
  }
}
