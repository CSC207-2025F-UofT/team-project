package use_case.browse_community;

import java.util.List;

/**
 * Output Data for the Browse Community Use Case, commenting on a post
 */
public class BrowseCommunityCommentOutputData {
    private final List<String> comments;

    public BrowseCommunityCommentOutputData(List<String> comments) {
        this.comments = comments;
    }

    public List<String> getComments() {
        return comments;
    }
}
