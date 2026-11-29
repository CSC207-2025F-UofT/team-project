package user_case.Reviews;

/**
 * Holds the movie ID used to request reviews
 */
public class ReviewsInputData {
    private final int movieId;

    /**
     * Creates ReviewsInputData with the dependencies required for its operation
     *
     * @param movieId the TMDB ID of the selected movie
     */
    public ReviewsInputData(int movieId){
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
