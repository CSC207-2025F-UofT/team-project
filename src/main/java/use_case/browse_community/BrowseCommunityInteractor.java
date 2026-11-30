package use_case.browse_community;

import entity.CommunityPost;
import use_case.CommunityDataAccessInterface;

import java.util.List;

public class BrowseCommunityInteractor implements BrowseCommunityInputBoundary {
    private final CommunityDataAccessInterface communitySaveDataAccess;
    private final BrowseCommunityOutputBoundary browseCommunityPresenter;

    public BrowseCommunityInteractor(CommunityDataAccessInterface communitySaveDataAccess,
                                     BrowseCommunityOutputBoundary browseCommunityPresenter) {
        this.communitySaveDataAccess = communitySaveDataAccess;
        this.browseCommunityPresenter = browseCommunityPresenter;
    }

    @Override
    public void execute(BrowseCommunityInputData inputData) {
        if (inputData.getUser() == null) {
            browseCommunityPresenter.prepareFailView("Not logged in!");
        } else {
            if (inputData instanceof BrowseCommunityCommentInputData) {
                BrowseCommunityCommentInputData commentInputData = (BrowseCommunityCommentInputData) inputData;

                if (commentInputData.getComment().isBlank()) {
                    browseCommunityPresenter.prepareFailView("Comment cannot be empty.");
                }
                else {
                    String projectId = inputData.getProjectId();
                    List<String> comments = getComments(projectId);
                    comments.add(inputData.getUser().getDisplayName() + ": " + commentInputData.getComment());
                    updateComment(projectId, comments);

                    BrowseCommunityCommentOutputData outputData = new BrowseCommunityCommentOutputData(
                            "Comment posted!", comments
                    );
                    browseCommunityPresenter.prepareSuccessView(outputData);
                }
            } else {
                String projectId = inputData.getProjectId();

                List<String> totalLike = getLikes(projectId);
                if (!totalLike.contains(inputData.getUser().getUserId())) {
                    totalLike.add(inputData.getUser().getUserId());
                    updateLike(projectId, totalLike);
                    BrowseCommunityLikeOutputData outputData = new BrowseCommunityLikeOutputData(
                            "Liked post!", totalLike
                    );
                    browseCommunityPresenter.prepareSuccessView(outputData);
                } else {
                    totalLike.remove(inputData.getUser().getUserId());
                    updateLike(projectId, totalLike);
                    BrowseCommunityLikeOutputData outputData = new BrowseCommunityLikeOutputData(
                            "Removed like.", totalLike
                    );
                    browseCommunityPresenter.prepareSuccessView(outputData);
                }
            }
        }
    }

    @Override
    public void loadCommunity() {
        List<CommunityPost> posts = communitySaveDataAccess.getAllCommunityPosts();
        BrowseCommunityLoadOutputData outputData = new BrowseCommunityLoadOutputData(
                "Loaded community posts.", posts
        );
        browseCommunityPresenter.prepareSuccessView(outputData);
    }

    private List<String> getLikes(String projectId) {
        return communitySaveDataAccess.getLikesFromCommunity(projectId);
    }

    private List<String> getComments(String projectId) {
        return communitySaveDataAccess.getCommentsFromCommunity(projectId);
    }

    private void updateLike(String projectId, List<String> likes) {
        communitySaveDataAccess.updateLikes(projectId, likes);
    }

    private void updateComment(String projectId, List<String> comments) {
        communitySaveDataAccess.updateComments(projectId, comments);
    }
}
