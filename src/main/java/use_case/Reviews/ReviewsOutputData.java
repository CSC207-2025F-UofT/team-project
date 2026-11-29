package use_case.Reviews;

import entities.MovieReview;
import java.util.List;

/**
 * Carries retrieved movie reviews to the presenter.
 */
public class ReviewsOutputData {
    private final List<MovieReview> reviews;

    /**
     * Cretaes ReviewsOutputData with the dependencies required for its operation
     *
     * @param reviews the retrieved movie review entities
     */
    public ReviewsOutputData(List<MovieReview> reviews){
        this.reviews = reviews;
    }

    /**
     * Retrieves reviews for the specified movie
     *
     * @return the retrieved movie review entities
     */
    public List<MovieReview> getReviews(){
        return reviews;
    }
}
