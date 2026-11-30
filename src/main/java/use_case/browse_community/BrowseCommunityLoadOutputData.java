package use_case.browse_community;

import entity.CommunityPost;

import java.util.List;

public class BrowseCommunityLoadOutputData {
    private final List<CommunityPost> posts;

    public BrowseCommunityLoadOutputData(List<CommunityPost> posts) {
        this.posts = posts;
    }

    public List<CommunityPost> getPosts() {
        return posts;
    }
}
