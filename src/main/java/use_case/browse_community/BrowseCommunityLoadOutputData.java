package use_case.browse_community;

import entity.CommunityPost;

import java.util.List;

public class BrowseCommunityLoadOutputData extends BrowseCommunityOutputData {
    private final List<CommunityPost> posts;

    public BrowseCommunityLoadOutputData(String message, List<CommunityPost> posts) {
        super(message);
        this.posts = posts;
    }

    public List<CommunityPost> getPosts() {
        return posts;
    }
}
