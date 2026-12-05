package interface_adapter.browse_closet;
// receives filtered items from interactor, storing them in state, and signals that the view can update


import use_case.browse_closet.BrowseClosetOutputBoundary;
import use_case.browse_closet.BrowseClosetOutputData;

public class BrowseClosetPresenter implements BrowseClosetOutputBoundary {
    private final BrowseClosetViewModel viewModel;

    public BrowseClosetPresenter(BrowseClosetViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(BrowseClosetOutputData outputData) {
        BrowseClosetState state = viewModel.getState();
        state.setItems(outputData.getItems());
        state.setCounts(outputData.getTotalCount(), outputData.getTopCount(), outputData.getBottomCount());
        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }
}






