package interface_adapter.browse_closet;

import java.util.ArrayList;
import java.util.List;
import use_case.browse_closet.BrowseClosetOutputBoundary;
import use_case.browse_closet.BrowseClosetOutputData;
import use_case.browse_closet.ClosetItemData;

/**
 * The presenter for the browse closet use case, which prepares closet data for the view.
 * receives filtered items from interactor, storing them in state.
 * signals that the view can update.
 */

public class BrowseClosetPresenter implements BrowseClosetOutputBoundary {
  private final BrowseClosetViewModel viewModel;

  public BrowseClosetPresenter(BrowseClosetViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(BrowseClosetOutputData outputData) {
    final BrowseClosetState state = viewModel.getState();

    // Convert use case data into view data, so the view never sees use case or entity classes.
    final List<ClosetItemDisplayData> items = new ArrayList<>();
    for (ClosetItemData data : outputData.getItems()) {
      items.add(new ClosetItemDisplayData(
          data.getName(),
          data.getCategory(),
          data.getColor(),
          data.getImagePath()));
    }

    state.setItems(items);
    state.setCounts(outputData.getTotalCount(),
            outputData.getTopCount(), outputData.getBottomCount());
    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }
}
