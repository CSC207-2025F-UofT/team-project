package interface_adapter.browse_community;

import use_case.browse_community.*;

/**
 * The Presenter for the Browse Community Use Case.
 */
public class BrowseCommunityPresenter implements BrowseCommunityOutputBoundary {
    private final CommunityViewModel viewModel;

    public BrowseCommunityPresenter(CommunityViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareLoadSuccessView(BrowseCommunityLoadOutputData outputData) {
        CommunityState state = viewModel.getState();
        state.setPosts(outputData.getPosts());

        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareLikeSuccessView(BrowseCommunityLikeOutputData outputData) {
        CommunityState state = viewModel.getState();
        state.setLikes(outputData.getLikes());

        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareCommentSuccessView(BrowseCommunityCommentOutputData outputData) {
        CommunityState state = viewModel.getState();
        state.setComments(outputData.getComments());

        viewModel.notifyStateChanged();
    }


    @Override
    public void prepareFailView(String message) {
        CommunityState state = viewModel.getState();
        state.setMessage(message);
        viewModel.notifyStateChanged();
    }
}
