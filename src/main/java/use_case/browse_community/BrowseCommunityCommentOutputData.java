package use_case.browse_community;

import java.util.List;

public class BrowseCommunityCommentOutputData {
    private final List<String> comments;

    public BrowseCommunityCommentOutputData(List<String> comments) {
        this.comments = comments;
    }

    public List<String> getComments() {
        return comments;
    }
}
