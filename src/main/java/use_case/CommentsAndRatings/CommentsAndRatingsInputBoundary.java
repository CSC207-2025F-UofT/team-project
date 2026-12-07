
package use_case.CommentsAndRatings;

/**
 * Defines the operation for requesting reviews for a movie.
 */
public interface CommentsAndRatingsInputBoundary {

    /**
     * Executes the CommentsAndRatings Use Case.
     *
     * @param inputData the input data for the use case
     */
    void execute(CommentsAndRatingsInputData inputData);
}
