package adapters.outfit.removeOutfit;

import uses.removeOutfit.RemoveOutfitInputBoundary;
import uses.removeOutfit.RemoveOutfitInputData;

/**
 * Controller for the remove-outfit use case, which deletes one of the user's collections: turns the
 * view's request into input data.
 */
public class RemoveOutfitController {
  private final RemoveOutfitInputBoundary interactor;

  public RemoveOutfitController(RemoveOutfitInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute(String outfitName) {
    interactor.execute(new RemoveOutfitInputData(outfitName));
  }
}
