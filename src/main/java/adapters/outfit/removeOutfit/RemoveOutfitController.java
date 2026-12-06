package adapters.outfit.removeOutfit;

import uses.removeOutfit.RemoveOutfitInputBoundary;
import uses.removeOutfit.RemoveOutfitInputData;

public class RemoveOutfitController {
  private final RemoveOutfitInputBoundary interactor;

  public RemoveOutfitController(RemoveOutfitInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute(String outfitName) {
    interactor.execute(new RemoveOutfitInputData(outfitName));
  }
}
