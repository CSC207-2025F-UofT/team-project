package use_case.browse_community;

import entity.CommunityPost;
import use_case.publish_project.PublishProjectDataAccessInterface;

import java.util.List;

public class BrowseCommunityInteractor implements BrowseCommunityInputBoundary {
    private final BrowseCommunityDataAccessInterface browseCommunityDataAccess;
    private final BrowseCommunityOutputBoundary browseCommunityPresenter;

    public BrowseCommunityInteractor(BrowseCommunityDataAccessInterface browseCommunityDataAccess,
                                     BrowseCommunityOutputBoundary browseCommunityPresenter) {
        this.browseCommunityDataAccess = browseCommunityDataAccess;
        this.browseCommunityPresenter = browseCommunityPresenter;
    }

    @Override
    public void loadCommunity() {
        List<CommunityPost> posts = browseCommunityDataAccess.getPosts();
        BrowseCommunityLoadOutputData outputData = new BrowseCommunityLoadOutputData(
                "Loaded community posts.", posts
        );
        browseCommunityPresenter.prepareLoadSuccessView(outputData);
    }

    @Override
    public void toggleLike(BrowseCommunityLikeInputData inputData) {
        if (inputData.getUser() == null) {
            browseCommunityPresenter.prepareFailView("Not logged in!");
        } else {
            String projectId = inputData.getProjectId();

            List<String> totalLike = getLikes(projectId);
            if (!totalLike.contains(inputData.getUser().getUserId())) {
                totalLike.add(inputData.getUser().getUserId());
                updateLike(projectId, totalLike);
                BrowseCommunityLikeOutputData outputData = new BrowseCommunityLikeOutputData(
                        "Liked post!", totalLike
                );
                browseCommunityPresenter.prepareLikeSuccessView(outputData);
            } else {
                totalLike.remove(inputData.getUser().getUserId());
                updateLike(projectId, totalLike);
                BrowseCommunityLikeOutputData outputData = new BrowseCommunityLikeOutputData(
                        "Removed like.", totalLike
                );
                browseCommunityPresenter.prepareLikeSuccessView(outputData);
            }
        }
    }

    @Override
    public void addComment(BrowseCommunityCommentInputData inputData) {
        if (inputData.getComment().isBlank()) {
            browseCommunityPresenter.prepareFailView("Comment cannot be empty.");
        }
        else {
            String projectId = inputData.getProjectId();
            List<String> comments = getComments(projectId);
            comments.add(inputData.getUser().getDisplayName() + ": " + inputData.getComment());
            updateComment(projectId, comments);

            BrowseCommunityCommentOutputData outputData = new BrowseCommunityCommentOutputData(
                    "Comment posted!", comments
            );
            browseCommunityPresenter.prepareCommentSuccessView(outputData);
        }
    }

    private List<String> getLikes(String projectId) {
        return browseCommunityDataAccess.getLikes(projectId);
    }

    private List<String> getComments(String projectId) {
        return browseCommunityDataAccess.getComments(projectId);
    }

    private void updateLike(String projectId, List<String> likes) {
        browseCommunityDataAccess.updateLikes(projectId, likes);
    }

    private void updateComment(String projectId, List<String> comments) {
        browseCommunityDataAccess.updateComments(projectId, comments);
    }
}
