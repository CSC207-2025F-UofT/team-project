package use_case.browse_community;

public interface BrowseCommunityOutputBoundary {
    void prepareSuccessView(BrowseCommunityOutputData message);

    void prepareFailView(String message);
}
