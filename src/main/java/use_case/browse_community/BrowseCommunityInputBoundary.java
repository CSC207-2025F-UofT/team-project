package use_case.browse_community;

import entity.CommunityPost;

import java.util.List;

public interface BrowseCommunityInputBoundary {
    void loadCommunity();
    void execute(BrowseCommunityInputData inputData);
}
