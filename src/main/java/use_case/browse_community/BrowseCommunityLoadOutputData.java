package use_case.browse_community;

import entity.CommunityPost;

import java.util.List;

/**
 * The Output Data for the Browse Community Use Case, loading the posts
 */
public class BrowseCommunityLoadOutputData {
    private final List<CommunityPost> posts;

    public BrowseCommunityLoadOutputData(List<CommunityPost> posts) {
        this.posts = posts;
    }

    public List<CommunityPost> getPosts() {
        return posts;
    }
}
