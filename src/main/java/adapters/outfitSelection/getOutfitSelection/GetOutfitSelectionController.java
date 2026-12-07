package adapters.outfitSelection.getOutfitSelection;

import uses.getOutfitSelection.GetOutfitSelectionInputBoundary;
import uses.getOutfitSelection.GetOutfitSelectionInputData;

public class GetOutfitSelectionController {
  private final GetOutfitSelectionInputBoundary interator;

  public GetOutfitSelectionController(GetOutfitSelectionInputBoundary interator) {
    this.interator = interator;
  }

  public void execute(String productID) {
    interator.execute(new GetOutfitSelectionInputData(productID));
  }
}
