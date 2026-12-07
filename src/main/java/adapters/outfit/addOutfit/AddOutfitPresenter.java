package adapters.outfit.addOutfit;

import adapters.outfit.OutfitState;
import adapters.outfit.OutfitViewModel;
import uses.addOutfit.AddOutfitOutputBoundary;

/**
 * Presenter for the add-outfit use case, which creates a new, empty collection for the user: turns
 * its results into view state.
 */
public class AddOutfitPresenter implements AddOutfitOutputBoundary {
  private final OutfitViewModel viewModel;

  public AddOutfitPresenter(OutfitViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView() {
    OutfitState state = viewModel.getState();
    state.setError(null);
    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }

  @Override
  public void prepareFailView(String failMessage) {
    OutfitState state = viewModel.getState();
    state.setError(failMessage);
    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }
}
