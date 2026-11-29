package use_case.browse_community;

import java.util.List;

public class BrowseCommunityCommentOutputData extends BrowseCommunityOutputData{
    private final List<String> comments;

    public BrowseCommunityCommentOutputData(String message, List<String> comments) {
        super(message);
        this.comments = comments;
    }

    public List<String> getComments() {
        return comments;
    }
}
