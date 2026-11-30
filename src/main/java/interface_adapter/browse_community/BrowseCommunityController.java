package interface_adapter.browse_community;

import entity.User;
import use_case.browse_community.BrowseCommunityCommentInputData;
import use_case.browse_community.BrowseCommunityInputBoundary;
import use_case.browse_community.BrowseCommunityInputData;
import use_case.browse_community.BrowseCommunityLikeInputData;

public class BrowseCommunityController {
    private final BrowseCommunityInputBoundary browseCommunityInputBoundary;

    public BrowseCommunityController(BrowseCommunityInputBoundary browseCommunityInputBoundary) {
        this.browseCommunityInputBoundary = browseCommunityInputBoundary;
    }

    public void execute(User user, String projectId) {
        BrowseCommunityLikeInputData inputData = new BrowseCommunityLikeInputData(user, projectId);
        browseCommunityInputBoundary.toggleLike(inputData);
    }

    public void execute(User user, String projectId, String comment) {
        BrowseCommunityCommentInputData inputData = new BrowseCommunityCommentInputData(user, projectId, comment);
        browseCommunityInputBoundary.addComment(inputData);
    }

    public void loadCommunity() {
        browseCommunityInputBoundary.loadCommunity();
    }
}
