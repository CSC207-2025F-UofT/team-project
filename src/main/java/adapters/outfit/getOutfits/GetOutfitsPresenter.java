package adapters.outfit.getOutfits;

import adapters.outfit.OutfitState;
import adapters.outfit.OutfitViewModel;
import uses.getOutfits.GetOutfitsOutputBoundary;
import uses.getOutfits.GetOutfitsOutputData;

/**
 * Presenter for the get-outfits use case, which lists the user's collections: turns its results
 * into view state.
 */
public class GetOutfitsPresenter implements GetOutfitsOutputBoundary {
  private final OutfitViewModel viewModel;

  public GetOutfitsPresenter(OutfitViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(GetOutfitsOutputData output) {
    OutfitState state = viewModel.getState();
    state.setError(null);
    state.setOutfitNames(output.getOutfits());
    state.setSelectedOutfit(null);
    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }
}
