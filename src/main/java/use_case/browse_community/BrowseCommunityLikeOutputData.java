package use_case.browse_community;

import java.util.List;

public class BrowseCommunityLikeOutputData {
    private final List<String> likes;

    public BrowseCommunityLikeOutputData(List<String> likes) {
        this.likes = likes;
    }

    public List<String> getLikes() {
        return likes;
    }
}
