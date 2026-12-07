package use_case.Poster;

import java.awt.image.BufferedImage;

/**
 * Output Data for the View Movie Poster Use Case.
 */
public final class PosterOutputData {

  /** The title of the movie. */
  private final String movieTitle;

  /** The retrieved poster image or fallback placeholder. */
  private final BufferedImage posterImage;

  /** Whether the provided image is a fallback placeholder. */
  private final boolean isPlaceholder;

  /**
   * Constructs a PosterOutputData object with poster details.
   *
   * @param newMovieTitle the title of the movie
   * @param newPosterImage the poster BufferedImage
   * @param placeholderFlag true if using a placeholder image, false otherwise
   */
  public PosterOutputData(final String newMovieTitle,
                          final BufferedImage newPosterImage,
                          final boolean placeholderFlag) {
    this.movieTitle = newMovieTitle;
    this.posterImage = newPosterImage;
    this.isPlaceholder = placeholderFlag;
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
   * Returns the poster image.
   *
   * @return the poster BufferedImage
   */
  public BufferedImage getPosterImage() {
    return posterImage;
  }

  /**
   * Returns whether the image is a placeholder.
   *
   * @return true if using a placeholder image, false otherwise
   */
  public boolean isPlaceholder() {
    return isPlaceholder;
  }
}
