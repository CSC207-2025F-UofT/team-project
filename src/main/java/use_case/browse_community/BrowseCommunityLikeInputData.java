package use_case.browse_community;

import entity.User;

/**
 * The Input Data for the Browse Community Use Case, liking a post
 */
public class BrowseCommunityLikeInputData extends BrowseCommunityInputData {
    public BrowseCommunityLikeInputData(User user, String projectId) {
        super(user, projectId);
    }
}
