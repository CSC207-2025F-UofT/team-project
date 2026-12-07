package adapters.outfitSelection.getOutfitSelection;

import uses.getOutfitSelection.GetOutfitSelectionInputBoundary;
import uses.getOutfitSelection.GetOutfitSelectionInputData;

/**
 * Controller for the get-outfit-selection use case, which lists the user's collections and which of
 * them hold a given product: turns the view's request into input data.
 */
public class GetOutfitSelectionController {
  private final GetOutfitSelectionInputBoundary interator;

  public GetOutfitSelectionController(GetOutfitSelectionInputBoundary interator) {
    this.interator = interator;
  }

  public void execute(String productID) {
    interator.execute(new GetOutfitSelectionInputData(productID));
  }
}
