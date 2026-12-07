package use_case.browse_community;

import entity.CommunityPost;
import entity.User;
import use_case.authentication.UserSession;

import java.util.List;

/**
 * The Browsing Community Interactor.
 */
public class BrowseCommunityInteractor implements BrowseCommunityInputBoundary {
    private final BrowseCommunityDataAccessInterface browseCommunityDataAccess;
    private final BrowseCommunityOutputBoundary browseCommunityPresenter;
    private final UserSession userSession;

    public BrowseCommunityInteractor(BrowseCommunityDataAccessInterface browseCommunityDataAccess,
                                     BrowseCommunityOutputBoundary browseCommunityPresenter, UserSession userSession) {
        this.browseCommunityDataAccess = browseCommunityDataAccess;
        this.browseCommunityPresenter = browseCommunityPresenter;
        this.userSession = userSession;
    }

    @Override
    public void loadCommunity() {
        List<CommunityPost> posts = browseCommunityDataAccess.getPosts();
        BrowseCommunityLoadOutputData outputData = new BrowseCommunityLoadOutputData(posts);
        browseCommunityPresenter.prepareLoadSuccessView(outputData);
    }

    @Override
    public void toggleLike(BrowseCommunityLikeInputData inputData) {
        User user = userSession.getCurrentUser();
        if (inputData.getProjectId() == null || inputData.getProjectId().isBlank()) {
            browseCommunityPresenter.prepareFailView("No such project exists.");
        }
        else if (user == null) {
            browseCommunityPresenter.prepareFailView("Not logged in!");
        } else {
            String projectId = inputData.getProjectId();

            // add if already liked, remove if not
            List<String> totalLike = getLikes(projectId);
            if (!totalLike.contains(user.getUserId())) {
                totalLike.add(user.getUserId());
            } else {
                totalLike.remove(user.getUserId());
            }
            updateLike(projectId, totalLike);
            BrowseCommunityLikeOutputData outputData = new BrowseCommunityLikeOutputData(totalLike);
            browseCommunityPresenter.prepareLikeSuccessView(outputData);
        }
    }

    @Override
    public void addComment(BrowseCommunityCommentInputData inputData) {
        User user = userSession.getCurrentUser();
        if (inputData.getProjectId() == null || inputData.getProjectId().isBlank()) {
            browseCommunityPresenter.prepareFailView("No such project exists.");
        } else if (inputData.getComment() == null || inputData.getComment().isBlank()) {
            browseCommunityPresenter.prepareFailView("Comment cannot be empty.");
        } else if (user == null) {
            browseCommunityPresenter.prepareFailView("Not logged in!");
        }
        else {
            String projectId = inputData.getProjectId();
            List<String> comments = getComments(projectId);
            comments.add(user.getDisplayName() + ": " + inputData.getComment());
            updateComment(projectId, comments);

            BrowseCommunityCommentOutputData outputData = new BrowseCommunityCommentOutputData(comments);

            browseCommunityPresenter.prepareCommentSuccessView(outputData);
        }
    }

    private List<String> getLikes(String projectId) {
        return browseCommunityDataAccess.getLikes(projectId);
    }

    private List<String> getComments(String projectId) {
        return browseCommunityDataAccess.getComments(projectId);
    }

    /**
     * Updates the like column according to the given project id
     * @param projectId project id of the project to update
     * @param likes new list of likes
     */
    private void updateLike(String projectId, List<String> likes) {
        browseCommunityDataAccess.updateLikes(projectId, likes);
    }

    /**
     * Updates the comment column according to the given project id
     * @param projectId project id of the project to update
     * @param comments new list of comments
     */
    private void updateComment(String projectId, List<String> comments) {
        browseCommunityDataAccess.updateComments(projectId, comments);
    }
}
