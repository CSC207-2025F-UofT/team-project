package use_case.browse_community;

import entity.User;

public class BrowseCommunityLikeInputData extends BrowseCommunityInputData {
    public BrowseCommunityLikeInputData(User user, String projectId) {
        super(user, projectId);
    }
}
