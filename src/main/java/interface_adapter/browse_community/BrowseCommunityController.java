package interface_adapter.browse_community;

import entity.User;
import use_case.browse_community.BrowseCommunityCommentInputData;
import use_case.browse_community.BrowseCommunityInputBoundary;
import use_case.browse_community.BrowseCommunityInputData;

public class BrowseCommunityController {
    private final BrowseCommunityInputBoundary browseCommunityInputBoundary;

    public BrowseCommunityController(BrowseCommunityInputBoundary browseCommunityInputBoundary) {
        this.browseCommunityInputBoundary = browseCommunityInputBoundary;
    }

    public void execute(User user, String projectId) {
        BrowseCommunityInputData inputData = new BrowseCommunityInputData(user, projectId);
        browseCommunityInputBoundary.execute(inputData);
    }

    public void execute(User user, String projectId, String comment) {
        BrowseCommunityCommentInputData inputData = new BrowseCommunityCommentInputData(user, projectId, comment);
        browseCommunityInputBoundary.execute(inputData);
    }

    public void loadCommunity() {
        browseCommunityInputBoundary.loadCommunity();
    }
}
