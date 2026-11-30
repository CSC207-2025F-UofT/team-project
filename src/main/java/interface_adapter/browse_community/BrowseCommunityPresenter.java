package interface_adapter.browse_community;

import use_case.browse_community.*;


public class BrowseCommunityPresenter implements BrowseCommunityOutputBoundary {
    private final CommunityViewModel viewModel;

    public BrowseCommunityPresenter(CommunityViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareLoadSuccessView(BrowseCommunityLoadOutputData outputData) {
        CommunityState state = viewModel.getState();
        state.setMessage(outputData.getMessage());
        state.setPosts(outputData.getPosts());

        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareLikeSuccessView(BrowseCommunityLikeOutputData outputData) {
        CommunityState state = viewModel.getState();
        state.setMessage(outputData.getMessage());
        state.setLikes(outputData.getLikes());

        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareCommentSuccessView(BrowseCommunityCommentOutputData outputData) {
        CommunityState state = viewModel.getState();
        state.setMessage(outputData.getMessage());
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
