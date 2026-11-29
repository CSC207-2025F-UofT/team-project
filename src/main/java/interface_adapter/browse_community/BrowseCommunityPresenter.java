package interface_adapter.browse_community;

import use_case.browse_community.BrowseCommunityCommentOutputData;
import use_case.browse_community.BrowseCommunityLikeOutputData;
import use_case.browse_community.BrowseCommunityOutputBoundary;
import use_case.browse_community.BrowseCommunityOutputData;


public class BrowseCommunityPresenter implements BrowseCommunityOutputBoundary {
    private final CommunityViewModel viewModel;

    public BrowseCommunityPresenter(CommunityViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(BrowseCommunityOutputData outputData) {
        CommunityState state = viewModel.getState();
        state.setMessage(outputData.getMessage());

        if (outputData instanceof BrowseCommunityLikeOutputData) {
            BrowseCommunityLikeOutputData likeOutputData = (BrowseCommunityLikeOutputData) outputData;
            state.setLikes(likeOutputData.getLikes());
        }
        else {
            BrowseCommunityCommentOutputData commentOutputData = (BrowseCommunityCommentOutputData) outputData;
            state.setComments(commentOutputData.getComments());
        }
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String message) {
        CommunityState state = viewModel.getState();
        state.setMessage(message);
        viewModel.notifyStateChanged();
    }
}
