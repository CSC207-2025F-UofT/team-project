package use_case.CommentsAndRatings;

/**
 * Holds the movie ID used to request reviews
 */
public class CommentsAndRatingsInputData {
    private final int movieId;

    /**
     * Creates CommentsAndRatingsInputData with the dependencies required for its operation
     *
     * @param movieId the TMDB ID of the selected movie
     */
    public CommentsAndRatingsInputData(int movieId){
        this.movieId = movieId;
    }

    /**
     * Returns the ID of the selected movie
     *
     * @return the TMDB movie ID
     */
    public int getMovieId(){
        return movieId;
    }
}
