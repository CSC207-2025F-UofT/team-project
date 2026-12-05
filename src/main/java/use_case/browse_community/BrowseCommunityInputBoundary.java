package use_case.browse_community;

import entity.CommunityPost;

import java.util.List;

public interface BrowseCommunityInputBoundary {
    /**
     * loads community from database
     */
    void loadCommunity();

    /**
     * toggles the like on a post (like, dislike)
     * @param inputData the input data
     */
    void toggleLike(BrowseCommunityLikeInputData inputData);

    /**
     * adds comment to a post
     * @param inputData the input data
     */
    void addComment(BrowseCommunityCommentInputData inputData);
}
