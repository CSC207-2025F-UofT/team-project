package use_case.Poster;

/**
 * Input Data for the View Movie Poster Use Case.
 */
public final class PosterInputData {

  /** The title of the movie. */
  private final String movieTitle;

  /** The poster URL or path for the movie. */
  private final String posterPath;

  /**
   * Constructs a PosterInputData object with title and poster path.
   *
   * @param newMovieTitle the title of the movie
   * @param newPosterPath the poster URL or path
   */
  public PosterInputData(final String newMovieTitle,
                         final String newPosterPath) {
    this.movieTitle = newMovieTitle;
    this.posterPath = newPosterPath;
  }

  /**
   * Returns the title of the movie.
   *
   * @return the movie title
   */
  public String getMovieTitle() {
    return movieTitle;
  }

  /**
   * Returns the poster URL or path.
   *
   * @return the poster path
   */
  public String getPosterPath() {
    return posterPath;
  }
}
