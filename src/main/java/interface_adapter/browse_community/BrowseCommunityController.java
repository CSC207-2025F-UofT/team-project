package interface_adapter.browse_community;

import entity.User;
import use_case.browse_community.BrowseCommunityCommentInputData;
import use_case.browse_community.BrowseCommunityInputBoundary;
import use_case.browse_community.BrowseCommunityInputData;
import use_case.browse_community.BrowseCommunityLikeInputData;

/**
 * The controller for the Browse Community Use Case.
 */
public class BrowseCommunityController {
    private final BrowseCommunityInputBoundary browseCommunityInputBoundary;

    public BrowseCommunityController(BrowseCommunityInputBoundary browseCommunityInputBoundary) {
        this.browseCommunityInputBoundary = browseCommunityInputBoundary;
    }

    /**
     * Executes user liking a post
     * @param user data of the User who clicked the like button
     * @param projectId id of the project liked
     */
    public void execute(User user, String projectId) {
        BrowseCommunityLikeInputData inputData = new BrowseCommunityLikeInputData(user, projectId);
        browseCommunityInputBoundary.toggleLike(inputData);
    }

    /**
     * Executes user commenting on a post
     * @param user data of the User who commented on the project
     * @param projectId id of the project commented
     * @param comment the comment User posted
     */
    public void execute(User user, String projectId, String comment) {
        BrowseCommunityCommentInputData inputData = new BrowseCommunityCommentInputData(user, projectId, comment);
        browseCommunityInputBoundary.addComment(inputData);
    }

    /**
     * Executes loading posts from community data
     */
    public void loadCommunity() {
        browseCommunityInputBoundary.loadCommunity();
    }
}
