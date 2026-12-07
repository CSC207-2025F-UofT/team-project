
package use_case.CommentsAndRatings;

/**
 * Defines how the CommentsAndRatings Use Case reports reviews or an error.
 */
public interface CommentsAndRatingsOutputBoundary {

    /**
     * Updates view state to reflect a successful CommentsAndRatings request.
     *
     * @param outputData the result data from the use case
     */
    void prepareSuccessView(CommentsAndRatingsOutputData outputData);

    /**
     * Updates view state to display a failed CommentsAndRatings request.
     *
     * @param errorMessage the message describing the failure
     */
    void prepareFailView(String errorMessage);
}
