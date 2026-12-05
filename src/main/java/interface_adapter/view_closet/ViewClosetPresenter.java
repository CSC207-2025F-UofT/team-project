package interface_adapter.view_closet;
// receives filtered items from interactor, storing them in state, and signals that the view can update

import java.util.ArrayList;
import java.util.List;

import use_case.view_closet.ClosetItemData;
import use_case.view_closet.BrowseClosetOutputBoundary;
import use_case.view_closet.BrowseClosetOutputData;

public class ViewClosetPresenter implements BrowseClosetOutputBoundary {
    private final ViewClosetViewModel viewModel;

    public ViewClosetPresenter(ViewClosetViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(BrowseClosetOutputData outputData) {
        final ViewClosetState state = viewModel.getState();

        // Convert use case data into view data, so the view never sees use case or entity classes.
        final List<ClosetItemViewData> items = new ArrayList<>();
        for (ClosetItemData data : outputData.getItems()) {
            items.add(new ClosetItemViewData(
                    data.getName(),
                    data.getCategory(),
                    data.getColor(),
                    data.getImagePath()));
        }

        state.setItems(items);
        state.setCounts(outputData.getTotalCount(), outputData.getTopCount(), outputData.getBottomCount());
        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }
}