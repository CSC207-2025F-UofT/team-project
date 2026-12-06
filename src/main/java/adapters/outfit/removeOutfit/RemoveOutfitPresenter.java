package adapters.outfit.removeOutfit;

import adapters.outfit.OutfitState;
import adapters.outfit.OutfitViewModel;
import uses.removeOutfit.RemoveOutfitOutputBoundary;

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
