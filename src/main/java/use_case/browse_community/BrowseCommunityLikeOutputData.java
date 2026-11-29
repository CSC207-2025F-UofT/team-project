package use_case.browse_community;

import java.util.List;

public class BrowseCommunityLikeOutputData extends BrowseCommunityOutputData {
    private final List<String> likes;

    public BrowseCommunityLikeOutputData(String message, List<String> likes) {
        super(message);
        this.likes = likes;
    }

    public List<String> getLikes() {
        return likes;
    }
}
