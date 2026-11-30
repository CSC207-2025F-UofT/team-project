package use_case.browse_community;

import entity.User;

public class BrowseCommunityCommentInputData extends BrowseCommunityInputData {
    private final String comment;

    public BrowseCommunityCommentInputData(User user, String projectId, String comment) {
        super(user, projectId);
        this.comment = comment;
    }

    public String getComment() {
        return comment;
    }
}
