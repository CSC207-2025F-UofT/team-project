package adapters.outfit.removeOutfit;

import adapters.outfit.OutfitState;
import adapters.outfit.OutfitViewModel;
import uses.removeOutfit.RemoveOutfitOutputBoundary;

/**
 * Presenter for the remove-outfit use case, which deletes one of the user's collections: turns its
 * results into view state.
 */
public class RemoveOutfitPresenter implements RemoveOutfitOutputBoundary {
  private final OutfitViewModel viewModel;

  public RemoveOutfitPresenter(OutfitViewModel viewModel) {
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
