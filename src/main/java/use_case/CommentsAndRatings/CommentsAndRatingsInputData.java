
package use_case.CommentsAndRatings;

/**
 * Holds the movie ID used to request reviews.
 */
public class CommentsAndRatingsInputData {

    /**
     * The TMDB ID of the selected movie.
     */
    private final int movieId;

    /**
     * Creates CommentsAndRatingsInputData with the selected movie ID.
     *
     * @param selectedMovieId the TMDB ID of the selected movie
     */
    public CommentsAndRatingsInputData(final int selectedMovieId) {
        this.movieId = selectedMovieId;
    }

    /**
     * Returns the ID of the selected movie.
     *
     * @return the TMDB movie ID
     */
    public int getMovieId() {
        return movieId;
    }
}
