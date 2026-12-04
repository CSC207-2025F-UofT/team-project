package interface_adapter.Poster;

import java.awt.image.BufferedImage;

/**
 * The state for the Movie Poster ViewModel.
 */
public class PosterState {
    private String movieTitle = "";
    private BufferedImage posterImage = null;
    private boolean isPlaceholder = false;

    public PosterState() {}

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public BufferedImage getPosterImage() {
        return posterImage;
    }

    public void setPosterImage(BufferedImage posterImage) {
        this.posterImage = posterImage;
    }

    public boolean isPlaceholder() {
        return isPlaceholder;
    }

    public void setPlaceholder(boolean placeholder) {
        isPlaceholder = placeholder;
    }
}