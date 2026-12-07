package adapters.outfit.getOutfitProducts;

import adapters.browse.ProductCard;
import adapters.outfit.OutfitState;
import adapters.outfit.OutfitViewModel;
import uses.browse.ProductSummary;
import uses.getOutfitProducts.GetOutfitProductsOutputBoundary;
import uses.getOutfitProducts.GetOutfitProductsOutputData;

import java.util.ArrayList;
import java.util.List;

/**
 * Presenter for the get-outfit-products use case, which lists the products in one collection: turns
 * its results into view state.
 */
public class GetOutfitProductsPresenter implements GetOutfitProductsOutputBoundary {
  private final OutfitViewModel viewModel;

  public GetOutfitProductsPresenter(OutfitViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(GetOutfitProductsOutputData output) {
    List<ProductCard> cards = new ArrayList<>();
    for (ProductSummary product : output.getProducts()) {
      cards.add(new ProductCard(product.getId(), product.getTitle(), product.getImageUrl(),
              product.getImageUrls()));
    }
    OutfitState state = viewModel.getState();
    state.setError(null);
    state.setProducts(cards);
    state.setSelectedOutfit(output.getSelectedOutfitName());
    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }
}
