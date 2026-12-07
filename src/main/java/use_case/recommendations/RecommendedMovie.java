package use_case.recommendations;

/** One recommendation as plain data, so the Movie entity stays inside the use case layer. */
public class RecommendedMovie {
  private final int movieId;
  private final String title;
  private final int releaseYear;
  private final String posterUrl;
  private final String becauseYouLiked;

  /**
   * Creates a recommendation.
   *
   * @param movieId the TMDB movie id
   * @param title the movie title
   * @param releaseYear the release year, or 0 if unknown
   * @param posterUrl the poster URL, or an empty string if there is none
   * @param becauseYouLiked the title of the rated movie that led to this recommendation
   */
  public RecommendedMovie(
      int movieId, String title, int releaseYear, String posterUrl, String becauseYouLiked) {
    this.movieId = movieId;
    this.title = title;
    this.releaseYear = releaseYear;
    this.posterUrl = posterUrl;
    this.becauseYouLiked = becauseYouLiked;
  }

  /**
   * Returns the TMDB movie id.
   *
   * @return the movie id
   */
  public int getMovieId() {
    return movieId;
  }

  /**
   * Returns the movie title.
   *
   * @return the title
   */
  public String getTitle() {
    return title;
  }

  /**
   * Returns the release year.
   *
   * @return the year, or 0 if TMDB did not provide one
   */
  public int getReleaseYear() {
    return releaseYear;
  }

  /**
   * Returns the poster URL.
   *
   * @return the URL, or an empty string if there is none
   */
  public String getPosterUrl() {
    return posterUrl;
  }

  /**
   * Returns the title of the rated movie that led to this recommendation.
   *
   * @return the seed movie's title
   */
  public String getBecauseYouLiked() {
    return becauseYouLiked;
  }
}
