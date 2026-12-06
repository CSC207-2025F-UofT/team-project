package adapters.outfitSelection.saveOutfitSelection;

import adapters.outfitSelection.OutfitSelectionState;
import adapters.outfitSelection.OutfitSelectionViewModel;
import uses.saveOutfitSelection.SaveOutfitSelectionOutputBoundary;

public class SaveOutfitSelectionPresenter implements SaveOutfitSelectionOutputBoundary {
  private final OutfitSelectionViewModel viewModel;

  public SaveOutfitSelectionPresenter(OutfitSelectionViewModel viewModel) {
    this.viewModel = viewModel;
  }

  public void prepareSuccessView() {
    OutfitSelectionState state = viewModel.getState();
    state.setSaved(true);
    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }
}
