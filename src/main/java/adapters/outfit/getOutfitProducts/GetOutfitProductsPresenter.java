package adapters.outfit.getOutfitProducts;

import adapters.outfit.OutfitState;
import adapters.outfit.OutfitViewModel;
import uses.getOutfitProducts.GetOutfitProductsOutputBoundary;
import uses.getOutfitProducts.GetOutfitProductsOutputData;

import java.util.Set;

public class GetOutfitProductsPresenter implements GetOutfitProductsOutputBoundary {
  private final OutfitViewModel viewModel;

  public GetOutfitProductsPresenter(OutfitViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(GetOutfitProductsOutputData output) {
    OutfitState state = viewModel.getState();
    state.setError(null);
    Set<String> productIDs = output.getProductIDs();
    state.setProductIDs(productIDs);
    state.setSelectedOutfit(output.getSelectedOutfitName());
    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }
}
