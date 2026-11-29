package user_case.Reviews;

/**
 * Defines the operation for requesting reviews for a movie
 */

public interface ReviewsInputBoundary {

    /**
     * Executes the Reviews Use Case
     * @param inputData the input data for the use case
     */
    void execute(ReviewsInputData inputData);
}
