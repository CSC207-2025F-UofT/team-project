package use_case.browse_community;

public interface BrowseCommunityOutputBoundary {
    /**
     * Prepares the success view for loading the posts for Browse Community Use Case
     * @param outputData the output data
     */
    void prepareLoadSuccessView(BrowseCommunityLoadOutputData outputData);

    /**
     * Prepares the success view for liking a post for Browse Community Use Case
     * @param outputData the output data
     */
    void prepareLikeSuccessView(BrowseCommunityLikeOutputData outputData);

    /**
     * Prepares the success view for commenting on a post for Browse Community Use Case
     * @param outputData the output data
     */
    void prepareCommentSuccessView(BrowseCommunityCommentOutputData outputData);

    /**
     * Prepares the fail view for Browse Community Use Case
     * @param message message to display
     */
    void prepareFailView(String message);
}
