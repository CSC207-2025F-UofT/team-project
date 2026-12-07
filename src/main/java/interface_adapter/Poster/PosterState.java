package interface_adapter.Poster;

import java.awt.image.BufferedImage;

/**
 * The state for the Movie Poster ViewModel.
 */
public final class PosterState {

  /** The title of the movie whose poster is displayed. */
  private String movieTitle = "";

  /** The loaded poster image or fallback placeholder. */
  private BufferedImage posterImage = null;

  /** Whether the current image is a fallback placeholder. */
  private boolean isPlaceholder = false;

  /**
   * Constructs an empty PosterState with default values.
   */
  public PosterState() { }

  /**
   * Returns the title of the movie.
   *
   * @return the movie title
   */
  public String getMovieTitle() {
    return movieTitle;
  }

  /**
   * Sets the title of the movie.
   *
   * @param newMovieTitle the movie title to set
   */
  public void setMovieTitle(final String newMovieTitle) {
    this.movieTitle = newMovieTitle;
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
   * Sets the poster image.
   *
   * @param newPosterImage the poster BufferedImage to set
   */
  public void setPosterImage(final BufferedImage newPosterImage) {
    this.posterImage = newPosterImage;
  }

  /**
   * Returns whether the displayed image is a placeholder.
   *
   * @return true if using a placeholder image, false otherwise
   */
  public boolean isPlaceholder() {
    return isPlaceholder;
  }

  /**
   * Sets whether the displayed image is a placeholder.
   *
   * @param placeholder true if using a placeholder image, false otherwise
   */
  public void setPlaceholder(final boolean placeholder) {
    this.isPlaceholder = placeholder;
  }
}
