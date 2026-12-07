package adapters.outfitSelection.addOutfit;

import adapters.outfitSelection.OutfitSelectionState;
import adapters.outfitSelection.OutfitSelectionViewModel;
import uses.addOutfit.AddOutfitOutputBoundary;

/**
 * Shows the result of creating an outfit from the outfit picker, so the picker can tick the
 * new outfit or show why it could not be created. The My Outfits page has its own presenter
 * for the same use case.
 */
public final class AddOutfitSelectionPresenter implements AddOutfitOutputBoundary {
  private final OutfitSelectionViewModel viewModel;

  public AddOutfitSelectionPresenter(OutfitSelectionViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView() {
    OutfitSelectionState state = viewModel.getState();
    state.setSaved(false);
    state.setError(null);
    state.setOutfitCreated(true);
    state.setCreateError(null);
    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }

  @Override
  public void prepareFailView(String failMessage) {
    OutfitSelectionState state = viewModel.getState();
    state.setSaved(false);
    state.setError(null);
    state.setOutfitCreated(false);
    state.setCreateError(failMessage);
    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }
}
