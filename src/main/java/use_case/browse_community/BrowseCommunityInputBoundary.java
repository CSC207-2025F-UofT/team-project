package use_case.browse_community;

import entity.CommunityPost;

import java.util.List;

public interface BrowseCommunityInputBoundary {
    void loadCommunity();
    void toggleLike(BrowseCommunityLikeInputData inputData);
    void addComment(BrowseCommunityCommentInputData inputData);
}
