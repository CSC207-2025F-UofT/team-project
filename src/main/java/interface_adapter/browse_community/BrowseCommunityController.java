package interface_adapter.browse_community;

import entity.User;
import use_case.browse_community.BrowseCommunityCommentInputData;
import use_case.browse_community.BrowseCommunityInputBoundary;

public class BrowseCommunityController {
    private final BrowseCommunityInputBoundary browseCommunityInputBoundary;

    public BrowseCommunityController(BrowseCommunityInputBoundary browseCommunityInputBoundary) {
        this.browseCommunityInputBoundary = browseCommunityInputBoundary;
    }

    public void execute(User user, String projectId, boolean liked) {
        BrowseCommunityLikedInputData inputData = new BrowseCommunityLikedInputData(user, projectId, liked);
        browseCommunityInputBoundary.execute(inputData);
    }

    public void execute(User user, String projectId, String comment) {
        BrowseCommunityCommentInputData inputData = new BrowseCommunityCommentInputData(user, projectId, comment);
        browseCommunityInputBoundary.execute(inputData);
    }
}
