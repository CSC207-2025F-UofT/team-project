package adapters.outfit.getOutfitProducts;

import uses.getOutfitProducts.GetOutfitProductsInputBoundary;
import uses.getOutfitProducts.GetOutfitProductsInputData;

public class GetOutfitProductsController {
  private final GetOutfitProductsInputBoundary interactor;

  public GetOutfitProductsController(GetOutfitProductsInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute(String outfitName) {
    interactor.execute(new GetOutfitProductsInputData(outfitName));
  }
}
