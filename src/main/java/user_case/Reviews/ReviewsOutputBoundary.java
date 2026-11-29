package user_case.Reviews;

/**
 * Defines how the Reviews Use Case reports reviews or an error
 */
public interface ReviewsOutputBoundary {

    /**
     * Updates view state to reflect successful Reviews request
     *
     * @param outputData the result data from the use case
     */
    void prepareSuccessView(ReviewsOutputData outputData);

    /**
     * Updates view state to display a failed Reviews request
     *
     * @param errorMessage the message describing the failure
     */
    void prepareFailView(String errorMessage);
}
