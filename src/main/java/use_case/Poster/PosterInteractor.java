package use_case.Poster;

import java.awt.image.BufferedImage;
import java.io.IOException;

/**
 * Interactor for the View Movie Poster Use Case.
 */
public class PosterInteractor implements PosterInputBoundary {
    private final PosterDataAccessInterface posterDataAccessObject;
    private final PosterOutputBoundary posterPresenter;

    public PosterInteractor(PosterDataAccessInterface posterDataAccessObject,
                            PosterOutputBoundary posterPresenter) {
        this.posterDataAccessObject = posterDataAccessObject;
        this.posterPresenter = posterPresenter;
    }

    @Override
    public void execute(PosterInputData inputData) {
        String posterUrl = inputData.getPosterPath();
        String title = inputData.getMovieTitle();

        // Extension 2a: Check for missing or invalid TMDB poster URL
        if (isInvalidPosterUrl(posterUrl)) {
            BufferedImage placeholder = posterDataAccessObject.getDefaultPlaceholderImage();
            posterPresenter.preparePosterView(new PosterOutputData(title, placeholder, true));
            return;
        }

        try {
            BufferedImage image = posterDataAccessObject.fetchPosterImage(posterUrl);
            if (image == null) {
                throw new IOException("Decoded image is null");
            }
            posterPresenter.preparePosterView(new PosterOutputData(title, image, false));
        } catch (IOException e) {
            // Extension 2a: Fallback to placeholder if network/decoding fails
            BufferedImage placeholder = posterDataAccessObject.getDefaultPlaceholderImage();
            posterPresenter.preparePosterView(new PosterOutputData(title, placeholder, true));
        }
    }

    private boolean isInvalidPosterUrl(String url) {
        return url == null
                || url.isBlank()
                || url.endsWith("null")
                || url.endsWith("/w500");
    }
}