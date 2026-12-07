package adapters.outfit.getOutfitProducts;

import uses.getOutfitProducts.GetOutfitProductsInputBoundary;
import uses.getOutfitProducts.GetOutfitProductsInputData;

/**
 * Controller for the get-outfit-products use case, which lists the products in one collection:
 * turns the view's request into input data.
 */
public class GetOutfitProductsController {
  private final GetOutfitProductsInputBoundary interactor;

  public GetOutfitProductsController(GetOutfitProductsInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute(String outfitName) {
    interactor.execute(new GetOutfitProductsInputData(outfitName));
  }
}
