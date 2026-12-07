package use_case.Poster;

import java.awt.image.BufferedImage;
import java.io.IOException;

/**
 * Interactor for the View Movie Poster Use Case.
 */
public final class PosterInteractor implements PosterInputBoundary {

  /** The data access object used to retrieve poster images. */
  private final PosterDataAccessInterface posterDataAccessObject;

  /** The presenter used to prepare the poster view output. */
  private final PosterOutputBoundary posterPresenter;

  /**
   * Constructs a PosterInteractor with the required DAO and presenter.
   *
   * @param dao the data access interface for fetching poster images
   * @param presenter the output boundary presenter for updating the view
   */
  public PosterInteractor(final PosterDataAccessInterface dao,
                          final PosterOutputBoundary presenter) {
    this.posterDataAccessObject = dao;
    this.posterPresenter = presenter;
  }

  @Override
  public void execute(final PosterInputData inputData) {
    String posterUrl = inputData.getPosterPath();
    String title = inputData.getMovieTitle();

    // Extension 2a: Check for missing or invalid TMDB poster URL
    if (isInvalidPosterUrl(posterUrl)) {
      BufferedImage placeholder =
          posterDataAccessObject.getDefaultPlaceholderImage();
      posterPresenter.preparePosterView(
          new PosterOutputData(title, placeholder, true));
      return;
    }

    try {
      BufferedImage image =
          posterDataAccessObject.fetchPosterImage(posterUrl);
      if (image == null) {
        throw new IOException("Decoded image is null");
      }
      posterPresenter.preparePosterView(
          new PosterOutputData(title, image, false));
    } catch (IOException e) {
      // Extension 2a: Fallback to placeholder if network/decoding fails
      BufferedImage placeholder =
          posterDataAccessObject.getDefaultPlaceholderImage();
      posterPresenter.preparePosterView(
          new PosterOutputData(title, placeholder, true));
    }
  }

  private boolean isInvalidPosterUrl(final String url) {
    return url == null
        || url.isBlank()
        || url.endsWith("null")
        || url.endsWith("/w500");
  }
}
