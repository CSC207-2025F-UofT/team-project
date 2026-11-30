package use_case.browse_community;

public interface BrowseCommunityOutputBoundary {
    void prepareLoadSuccessView(BrowseCommunityLoadOutputData outputData);
    void prepareLikeSuccessView(BrowseCommunityLikeOutputData outputData);
    void prepareCommentSuccessView(BrowseCommunityCommentOutputData outputData);
    void prepareFailView(String message);
}
